package com.example.netwatch.infra;

import android.util.Log;

import com.example.netwatch.dao.snmpResponseListener_Dao;
import com.example.netwatch.dao.snmpwalker_Dao;

import com.example.netwatch.objects.UserProfile;
import com.example.netwatch.objects.ipv4;
import com.example.netwatch.objects.snmpResult;
import com.example.netwatch.objects.discoveredTarget;
import com.example.netwatch.objects.OIDs;

import com.example.netwatch.infra.networkScanner;

import org.snmp4j.Snmp;
import org.snmp4j.PDU;
import org.snmp4j.ScopedPDU;
import org.snmp4j.UserTarget;
import org.snmp4j.TransportMapping;

import org.snmp4j.event.ResponseEvent;
import org.snmp4j.event.ResponseListener;

import org.snmp4j.mp.MPv3;
import org.snmp4j.mp.SnmpConstants;

import org.snmp4j.security.AuthGeneric;
import org.snmp4j.security.AuthSHA;
import org.snmp4j.security.PrivacyGeneric;
import org.snmp4j.security.PrivAES128;
import org.snmp4j.security.SecurityLevel;
import org.snmp4j.security.SecurityModels;
import org.snmp4j.security.SecurityProtocols;
import org.snmp4j.security.USM;
import org.snmp4j.security.UsmUser;

import org.snmp4j.smi.OID;
import org.snmp4j.smi.OctetString;
import org.snmp4j.smi.UdpAddress;
import org.snmp4j.smi.VariableBinding;
import org.snmp4j.smi.Null;

import org.snmp4j.transport.DefaultUdpTransportMapping;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;


import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Collections;


/**
 * SNMPv3 walker based on SNMP4J.
 * @see <a href="https://www.snmp4j.org/doc/">SNMP4J API documentation</a>
 */
public class snmpWalker implements snmpwalker_Dao, AutoCloseable {

    //* ============================================================
    //* Variables
    //* ============================================================
        public  enum RequestType {
            //? Enumeration for Message types
            //? Enums are static by default !ദ്ദി ˉ͈̀꒳ˉ͈́ )✧
            GET,
            GETNEXT,
            GETBULK
        }

        //! Static Variables    _____________________________________________
            private static final int DEFAULT_TIMEOUT = 1500;
            private static final int DEFAULT_RETRIES = 3;
            private static final int DEFAULT_MAX_REPETITIONS = 20;

            // Limite de sécurité pour éviter les parcours infinis
            private static final int MAX_BULK_REQUESTS = 10000;
            private static final String LOG_TAG = "SNMP_Test";
        //! =============================================================

         //* Attributes ___________________________________________________
            private final UserProfile userProfile;
            private Snmp snmp;
            private TransportMapping<UdpAddress> transport;
            private List<OID> oids = new ArrayList<>();
                //? Hosts the OIDs to be interrogated by
            private RequestType requestType = RequestType.GETBULK;
            private Class<? extends AuthGeneric> authProtocol = AuthSHA.class;
            private Class<? extends PrivacyGeneric> privProtocol = PrivAES128.class;
            private snmpResponseListener_Dao listener;
            private ipv4 defaultAddress;
            private int timeout = DEFAULT_TIMEOUT;
            private int retries = DEFAULT_RETRIES;
            private int maxRepetitions = DEFAULT_MAX_REPETITIONS;
            private boolean closed = false;
                //* Registers if the session is closed not
                //* returned by isClosed()


            //? Discovery attributes __________________________
                private final networkScanner scanner = new networkScanner();
                private final List<discoveredTarget> discoveredTargets =
                        Collections.synchronizedList(new ArrayList<>());
                private final ExecutorService operationExecutor =
                        Executors.newSingleThreadExecutor();
                private static final int DISCOVERY_THREADS = 32;
                private static final int DISCOVERY_BATCH_SIZE = 128;

            //? ===============================================


    //! ============================================================
    //! Constructors
    //! ============================================================

    public snmpWalker(UserProfile userProfile) throws IOException {

        this.userProfile = Objects.requireNonNull(userProfile);

        initializeSession();
    }


    public snmpWalker(
            UserProfile userProfile,
            Class<? extends AuthGeneric> authProtocol,
            Class<? extends PrivacyGeneric> privProtocol
    ) throws IOException {

        this.userProfile = Objects.requireNonNull(userProfile);

        this.authProtocol = Objects.requireNonNull(authProtocol);
        this.privProtocol = Objects.requireNonNull(privProtocol);

        initializeSession();
    }


    // ============================================================
    // Initialisation SNMP
    // ============================================================

    private void initializeSession() throws IOException {

        transport = new DefaultUdpTransportMapping();

        snmp = new Snmp(transport);

        setSnmpv3(
                snmp,
                userProfile.getSecurityName(),
                userProfile.getAuthPass(),
                userProfile.getPrivPass(),
                authProtocol,
                privProtocol
        );

        transport.listen();
    }


    // ============================================================
    // Configuration SNMPv3
    // ============================================================

    @Override
    public Snmp setSnmpv3(
            Snmp snmp,
            String securityName,
            String authPass,
            String privPass,
            Class<? extends AuthGeneric> authProtocol,
            Class<? extends PrivacyGeneric> privProtocol
    ) {

        try {

            SecurityProtocols protocols =
                    SecurityProtocols.getInstance();

            protocols.addDefaultProtocols();

            AuthGeneric auth =
                    authProtocol.getDeclaredConstructor().newInstance();

            PrivacyGeneric privacy =
                    privProtocol.getDeclaredConstructor().newInstance();

            protocols.addAuthenticationProtocol(auth);
            protocols.addPrivacyProtocol(privacy);

            USM usm = new USM(
                    protocols,
                    new OctetString(MPv3.createLocalEngineID()),
                    0
            );

            SecurityModels.getInstance().addSecurityModel(usm);

            UsmUser user = new UsmUser(
                    new OctetString(securityName),
                    auth.getID(),
                    new OctetString(authPass),
                    privacy.getID(),
                    new OctetString(privPass)
            );

            usm.addUser(new OctetString(securityName), user);

            return snmp;

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Impossible de configurer SNMPv3",
                    e
            );
        }
    }


    @Override
    public Snmp setSnmpv3(
            Snmp snmp,
            String securityName,
            String authPass,
            String privPass
    ) {

        return setSnmpv3(
                snmp,
                securityName,
                authPass,
                privPass,
                authProtocol,
                privProtocol
        );
    }


    // ============================================================
    // Configuration des OIDs
    // ============================================================

    @Override
    public ScopedPDU setOID(ScopedPDU pdu, List<OID> oids) {

        Objects.requireNonNull(pdu);
        Objects.requireNonNull(oids);

        for (OID oid : oids) {
            pdu.add(new VariableBinding(new OID(oid)));
        }

        return pdu;
    }


    public void setOIDs(List<OID> oids) {

        Objects.requireNonNull(oids);

        this.oids = new ArrayList<>();

        for (OID oid : oids) {
            this.oids.add(new OID(oid));
        }
    }


    public void addOID(OID oid) {

        this.oids.add(new OID(Objects.requireNonNull(oid)));
    }


    public void clearOIDs() {

        this.oids.clear();
    }


    // ============================================================
    // Configuration générale
    // ============================================================

    public void setListener(snmpResponseListener_Dao listener) {

        this.listener = Objects.requireNonNull(listener);
    }


    public void setDefaultAddress(ipv4 address) {

        this.defaultAddress = Objects.requireNonNull(address);
    }


    public void setRequestType(RequestType requestType) {

        this.requestType = Objects.requireNonNull(requestType);
    }


    public void setMaxRepetitions(int repetitions) {

        if (repetitions < 1) {
            throw new IllegalArgumentException(
                    "maxRepetitions doit être supérieur à zéro"
            );
        }

        this.maxRepetitions = repetitions;
    }


    public void setTimeout(int timeout) {

        if (timeout < 1) {
            throw new IllegalArgumentException(
                    "Le timeout doit être supérieur à zéro"
            );
        }

        this.timeout = timeout;
    }


    public void setRetries(int retries) {

        if (retries < 0) {
            throw new IllegalArgumentException(
                    "Le nombre de retries ne peut pas être négatif"
            );
        }

        this.retries = retries;
    }


    // ============================================================
    // Création de la cible SNMP
    // ============================================================

    private UserTarget<UdpAddress> createTarget(
            ipv4 address,
            int port
    ) {

        String ip = addressToString(address);

        UserTarget<UdpAddress> target = new UserTarget<>();

        target.setAddress(new UdpAddress(ip + "/" + port));

        target.setVersion(SnmpConstants.version3);

        target.setSecurityLevel(SecurityLevel.AUTH_PRIV);

        target.setSecurityName(
                new OctetString(userProfile.getSecurityName())
        );

        target.setTimeout(timeout);
        target.setRetries(retries);

        return target;
    }


    private String addressToString(ipv4 address) {

        Short[] octets = address.getAddress();

        if (octets == null || octets.length != 4) {
            throw new IllegalArgumentException("Adresse IPv4 invalide");
        }

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < octets.length; i++) {

            if (octets[i] == null ||
                    octets[i] < 0 ||
                    octets[i] > 255) {

                throw new IllegalArgumentException("Octet IPv4 invalide");
            }

            if (i > 0) {
                result.append(".");
            }

            result.append(octets[i]);
        }

        return result.toString();
    }


    private int getDefaultPort() {

        int[] ports = userProfile.getPorts();

        if (ports == null || ports.length == 0) {
            return 161;
        }

        int port = ports[0];

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port UDP invalide");
        }

        return port;
    }


    // ============================================================
    // Envoi des messages
    // ============================================================

    @Override
    public void sendMSG(ipv4 address, boolean asynchronous) {

        ensureReady();

        Objects.requireNonNull(address);

        int port = getDefaultPort();

        UserTarget<UdpAddress> target = createTarget(address, port);
            //? Initialize a Target object from snmp4j


        if (requestType == RequestType.GETBULK) {

            if (asynchronous) {
                startBulkAsync(address, port, target, 0);
            } else {
                try {
                    startBulkSync(address, port, target);
                    listener.onComplete();
                } catch (Exception e) {
                    notifyError(e);
                }
            }

        } else {

            ScopedPDU pdu = new ScopedPDU();

            if (requestType == RequestType.GET) {
                pdu.setType(PDU.GET);
            } else {
                pdu.setType(PDU.GETNEXT);
            }

            setOID(pdu, oids);

            if (asynchronous) {
                sendAsync(pdu, target, address, port);

            } else {
                try {
                    sendSync(pdu, target, address, port);
                    listener.onComplete();
                } catch (Exception e) {
                    notifyError(e);
                }
            }
        }
    }


    @Override
    public void sendMSG(ipv4 address) {

        sendMSG(address, true);
    }

// ============================================================
// Messages to discovered targets
// ============================================================

    @Override
    public void sendMSG() {
        //? Default mode is asynchronous
        sendMSG(true);
    }

    @Override
    public void sendMSG(boolean asynchronous) {

        ensureReady();

        List<discoveredTarget> targets = getDiscoveredTargets();

        if (targets.isEmpty()) {
            throw new IllegalStateException(
                    "No discovered SNMP target. Call discover() first."
            );
        }

        Runnable task = () -> {

            try {

                for (discoveredTarget target : targets) {
                    try {

                        sendTargetSync(
                                target.getAddress(),
                                target.getPort()
                        );
                    } catch (Exception e) {
                        //? Continue with the next discovered target
                        notifyError(e);
                    }
                }

                listener.onComplete();
            } catch (Exception e) {

                notifyError(e);
            }
        };

        if (asynchronous) {
            operationExecutor.execute(task);
        } else {
            task.run();
        }
    }


//? Send configured requests to one discovered target

    private void sendTargetSync(ipv4 address, int port)
            throws IOException {

        UserTarget<UdpAddress> target =
                createTarget(address, port);

        if (requestType == RequestType.GETBULK) {

            startBulkSync(address, port, target);

        } else {

            ScopedPDU pdu = new ScopedPDU();

            if (requestType == RequestType.GET) {
                pdu.setType(PDU.GET);
            } else {
                pdu.setType(PDU.GETNEXT);
            }

            setOID(pdu, oids);

            ResponseEvent event = snmp.send(pdu, target);

            if (event == null || event.getResponse() == null) {
                throw new SocketTimeoutException(
                        "SNMP timeout for " + address + ":" + port
                );
            }

            PDU response = event.getResponse();

            checkResponse(response);

            processResponse(response, address, port);
        }
    }

// ============================================================


    public void discover() {
        //? Default discovery mode is asynchronous
        discover(true);
    }

    public void discover(boolean asynchronous) {

        ensureSessionReady();

        Runnable task = this::performDiscovery;

        if (asynchronous) {
            operationExecutor.execute(task);
        } else {
            task.run();
        }
    }
    private void performDiscovery() {

        try {

            discoveredTargets.clear();

            //? Generate candidate addresses

            List<ipv4> addresses;

            if (userProfile.isBruteForce()) {

                addresses = scanner.getAddresses(
                        userProfile.getNetwork()
                );

            } else {

                addresses = scanner.pingRange(
                        userProfile.getNetwork()
                );
                Log.i(LOG_TAG,"The targets are"+addresses);
            }

            //? Prepare discovery OIDs

            List<OID> discoveryOIDs = new ArrayList<>();

            discoveryOIDs.add(
                    new OID(OIDs.SYS_OBJECT_ID.getOid())
            );

            discoveryOIDs.add(
                    new OID(OIDs.SYS_DESCR.getOid())
            );

            //? Interrogate configured ports

            int[] ports = userProfile.getPorts();

            ExecutorService workers =
                    Executors.newFixedThreadPool(DISCOVERY_THREADS);

            CompletionService<DiscoveryResult> completion =
                    new ExecutorCompletionService<>(workers);

            try {

                for (int start = 0;
                     start < addresses.size();
                     start += DISCOVERY_BATCH_SIZE) {

                    int end = Math.min(
                            start + DISCOVERY_BATCH_SIZE,
                            addresses.size()
                    );

                    int submitted = 0;

                    for (int i = start; i < end; i++) {

                        ipv4 address = addresses.get(i);

                        for (int port : ports) {

                            completion.submit(() ->
                                    probeTarget(
                                            address,
                                            port,
                                            discoveryOIDs
                                    )
                            );

                            submitted++;
                        }
                    }

                    //? Collect current batch

                    for (int i = 0; i < submitted; i++) {

                        try {

                            Future<DiscoveryResult> future =
                                    completion.take();

                            DiscoveryResult result = future.get();

                            if (result != null) {

                                if (!discoveredTargets.contains(result.target)) {
                                    discoveredTargets.add(result.target);
                                }

                                for (snmpResult response : result.results) {
                                    notifyResponse(response);
                                }
                            }

                        } catch (ExecutionException e) {
                            //? A failed target must not stop discovery
                        }
                    }
                }

            } finally {
                workers.shutdownNow();
            }

            listener.onComplete();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            notifyError(e);

        } catch (Exception e) {

            notifyError(e);
        }
    }
    //? Probe one address and one UDP port

    private DiscoveryResult probeTarget(
            ipv4 address,
            int port,
            List<OID> discoveryOIDs
    ) {

        try {

            UserTarget<UdpAddress> target =
                    createTarget(address, port);

            ScopedPDU pdu = new ScopedPDU();

            pdu.setType(PDU.GET);

            setOID(pdu, discoveryOIDs);

            ResponseEvent event = snmp.send(pdu, target);

            if (event == null || event.getResponse() == null) {
                return null;
            }

            PDU response = event.getResponse();

            if (response.getErrorStatus() != PDU.noError) {
                return null;
            }

            List<snmpResult> results = new ArrayList<>();

            boolean validSysObjectID = false;

            for (VariableBinding binding : response.getVariableBindings()) {

                if (binding.getVariable() instanceof Null
                        && Null.isExceptionSyntax(
                        binding.getVariable().getSyntax()
                )) {
                    continue;
                }

                if (binding.getOid().equals(
                        new OID(OIDs.SYS_OBJECT_ID.getOid())
                )) {
                    validSysObjectID = true;
                }

                results.add(
                        new snmpResult(
                                address,
                                port,
                                binding.getOid(),
                                binding.getVariable()
                        )
                );
            }

            //? A valid sysObjectID confirms an SNMP agent response

            if (!validSysObjectID) {
                return null;
            }

            return new DiscoveryResult(
                    new discoveredTarget(address, port),
                    results
            );

        } catch (Exception ignored) {

            //? No response or invalid SNMP credentials
            return null;
        }
    }


//? Return a copy of discovered targets

    public List<discoveredTarget> getDiscoveredTargets() {

        synchronized (discoveredTargets) {
            return new ArrayList<>(discoveredTargets);
        }
    }


    // ============================================================
    // GET et GETNEXT : envoi asynchrone
    // ============================================================

    private void sendAsync(
            ScopedPDU pdu,
            UserTarget<UdpAddress> target,
            ipv4 address,
            int port
    ) {

        try {

            snmp.send(
                    pdu,
                    target,
                    null,
                    new ResponseListener() {

                        @Override
                        public void onResponse(ResponseEvent event) {

                            try {

                                PDU response = event.getResponse();

                                if (response == null) {
                                    notifyError(
                                            new SocketTimeoutException(
                                                    "Délai SNMP dépassé"
                                            )
                                    );
                                    return;
                                }

                                checkResponse(response);

                                processResponse(response, address, port);

                                listener.onComplete();

                            } catch (Exception e) {

                                notifyError(e);
                            }
                        }
                    }
            );

        } catch (IOException e) {

            notifyError(e);
        }
    }


    // ============================================================
    // GET et GETNEXT : envoi synchrone
    // ============================================================

    private void sendSync(
            ScopedPDU pdu,
            UserTarget<UdpAddress> target,
            ipv4 address,
            int port
    ) throws IOException {

        ResponseEvent event = snmp.send(pdu, target);

        if (event == null || event.getResponse() == null) {
            throw new SocketTimeoutException(
                    "Délai SNMP dépassé"
            );
        }

        PDU response = event.getResponse();

        checkResponse(response);

        processResponse(response, address, port);
    }


        private void notifyResponse(snmpResult result) {

            if (listener != null) {
                listener.onResponse(result);
            }
        }


    // ============================================================
    // GETBULK : parcours synchrone
    // ============================================================

    private void startBulkSync(
            ipv4 address,
            int port,
            UserTarget<UdpAddress> target
    ) throws IOException {

        for (OID root : oids) {

            OID cursor = new OID(root);

            int requestCount = 0;

            boolean finished = false;

            while (!finished) {

                if (++requestCount > MAX_BULK_REQUESTS) {
                    throw new IOException(
                            "Limite de parcours GETBULK atteinte"
                    );
                }

                ScopedPDU pdu = createBulkPDU(cursor);

                ResponseEvent event = snmp.send(pdu, target);

                if (event == null || event.getResponse() == null) {
                    throw new SocketTimeoutException(
                            "Délai GETBULK dépassé"
                    );
                }

                PDU response = event.getResponse();

                checkResponse(response);

                OID nextCursor = processBulkResponse(
                        response,
                        root,
                        cursor,
                        address,
                        port
                );

                if (nextCursor == null) {
                    finished = true;
                } else {
                    cursor = nextCursor;
                }
            }
        }
    }


    // ============================================================
    // GETBULK : parcours asynchrone
    // ============================================================

    private void startBulkAsync(
            ipv4 address,
            int port,
            UserTarget<UdpAddress> target,
            int rootIndex
    ) {

        if (rootIndex >= oids.size()) {

            listener.onComplete();
            return;
        }

        OID root = oids.get(rootIndex);

        sendBulkAsync(
                address,
                port,
                target,
                root,
                new OID(root),
                rootIndex,
                0
        );
    }


    private void sendBulkAsync(
            ipv4 address,
            int port,
            UserTarget<UdpAddress> target,
            OID root,
            OID cursor,
            int rootIndex,
            int requestCount
    ) {

        if (requestCount >= MAX_BULK_REQUESTS) {

            notifyError(new IOException(
                    "Limite de parcours GETBULK atteinte"
            ));

            return;
        }

        ScopedPDU pdu = createBulkPDU(cursor);

        try {

            snmp.send(
                    pdu,
                    target,
                    null,
                    new ResponseListener() {

                        @Override
                        public void onResponse(ResponseEvent event) {

                            try {

                                PDU response = event.getResponse();

                                if (response == null) {
                                    throw new SocketTimeoutException(
                                            "Délai GETBULK dépassé"
                                    );
                                }

                                checkResponse(response);

                                OID nextCursor = processBulkResponse(
                                        response,
                                        root,
                                        cursor,
                                        address,
                                        port
                                );

                                if (nextCursor == null) {

                                    startBulkAsync(
                                            address,
                                            port,
                                            target,
                                            rootIndex + 1
                                    );

                                } else {

                                    sendBulkAsync(
                                            address,
                                            port,
                                            target,
                                            root,
                                            nextCursor,
                                            rootIndex,
                                            requestCount + 1
                                    );
                                }

                            } catch (Exception e) {

                                notifyError(e);
                            }
                        }
                    }
            );

        } catch (IOException e) {

            notifyError(e);
        }
    }


    private ScopedPDU createBulkPDU(OID cursor) {

        ScopedPDU pdu = new ScopedPDU();

        pdu.setType(PDU.GETBULK);

        pdu.setNonRepeaters(0);

        pdu.setMaxRepetitions(maxRepetitions);

        pdu.add(new VariableBinding(new OID(cursor)));

        return pdu;
    }


    // ============================================================
    // Traitement des réponses
    // ============================================================

    private void processResponse(
            PDU response,
            ipv4 address,
            int port
    ) {

        for (VariableBinding binding : response.getVariableBindings()) {

            listener.onResponse(
                    new snmpResult(
                            address,
                            port,
                            binding.getOid(),
                            binding.getVariable()
                    )
            );
        }
    }


    private OID processBulkResponse(
            PDU response,
            OID root,
            OID previousCursor,
            ipv4 address,
            int port
    ) {

        OID nextCursor = null;

        for (VariableBinding binding : response.getVariableBindings()) {

            OID returnedOID = binding.getOid();

            if (isEndOfMib(binding)) {
                return null;
            }

            if (!isWithinSubtree(root, returnedOID)) {
                return null;
            }

            if (returnedOID.compareTo(previousCursor) <= 0) {
                return null;
            }

            listener.onResponse(
                    new snmpResult(
                            address,
                            port,
                            returnedOID,
                            binding.getVariable()
                    )
            );

            nextCursor = returnedOID;
        }

        return nextCursor;
    }


    private boolean isEndOfMib(VariableBinding binding) {

        return binding.getVariable() instanceof Null
                && Null.isExceptionSyntax(
                binding.getVariable().getSyntax()
        );
    }

    private boolean isWithinSubtree(OID root, OID candidate) {

        if (candidate.size() < root.size()) {
            return false;
        }

        for (int i = 0; i < root.size(); i++) {

            if (root.get(i) != candidate.get(i)) {
                return false;
            }
        }

        return true;
    }


    // ============================================================
    // Vérification des réponses
    // ============================================================

    private void checkResponse(PDU response) throws IOException {

        if (response.getErrorStatus() != PDU.noError) {

            throw new IOException(
                    "Erreur SNMP : " +
                            response.getErrorStatusText()
            );
        }
    }

    private void notifyError(Exception exception) {

        if (listener != null) {
            listener.onError(exception);
        }
    }


    private void ensureReady() {

        ensureSessionReady();

        if (oids.isEmpty()) {
            throw new IllegalStateException(
                    "No OID assigned"
            );
        }
    }

    private void ensureSessionReady() {

        if (closed || snmp == null) {
            throw new IllegalStateException(
                    "SNMP session is either closed or not initialized"
            );
        }

        if (listener == null) {
            throw new IllegalStateException(
                    "No SNMP listener assigned"
            );
        }
    }


    // ============================================================
    // Fermeture
    // ============================================================

    @Override
    public void close() throws IOException {

        if (!closed) {

            closed = true;

            operationExecutor.shutdownNow();

            if (snmp != null) {
                snmp.close();
            }
        }
    }

    public boolean isClosed(){
        return closed;
    }

    //! Internal Classes :  ____________________________
        //* Is used here to avoid call-out trought threads
    private static class DiscoveryResult {

        private final discoveredTarget target;
        private final List<snmpResult> results;

        private DiscoveryResult(
                discoveredTarget target,
                List<snmpResult> results
        ) {
            this.target = target;
            this.results = results;
        }
    }


}

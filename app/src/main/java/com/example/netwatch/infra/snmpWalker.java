package com.example.netwatch.infra;

import com.example.netwatch.dao.snmpwalker_Dao;
import com.example.netwatch.infra.snmpResponseListener;
import com.example.netwatch.objects.UserProfile;
import com.example.netwatch.objects.ipv4;
import com.example.netwatch.objects.snmpResult;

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
import org.snmp4j.smi.SMIConstants;

import org.snmp4j.transport.DefaultUdpTransportMapping;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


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
            private static final int DEFAULT_TIMEOUT = 3000;
            private static final int DEFAULT_RETRIES = 2;
            private static final int DEFAULT_MAX_REPETITIONS = 10;

            // Limite de sécurité pour éviter les parcours infinis
            private static final int MAX_BULK_REQUESTS = 10000;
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

            private snmpResponseListener listener;

            private ipv4 defaultAddress;

            private int timeout = DEFAULT_TIMEOUT;
            private int retries = DEFAULT_RETRIES;
            private int maxRepetitions = DEFAULT_MAX_REPETITIONS;

            private boolean closed = false;
                //* Registers if the session is closed not
                //* returned by isClosed()


    // ============================================================
    // Constructeurs
    // ============================================================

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

    public void setListener(snmpResponseListener listener) {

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
                startBulkSync(address, port, target);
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
                sendAsync(pdu, target);
            } else {
                sendSync(pdu, target, address, port);
            }
        }
    }


    @Override
    public void sendMSG(ipv4 address) {

        sendMSG(address, true);
    }


    @Override
    public void sendMSG(boolean asynchronous) {

        if (defaultAddress == null) {
            throw new IllegalStateException(
                    "Aucune adresse par défaut configurée"
            );
        }

        sendMSG(defaultAddress, asynchronous);
    }


    @Override
    public void sendMSG() {

        sendMSG(true);
    }


    // ============================================================
    // GET et GETNEXT : envoi asynchrone
    // ============================================================

    private void sendAsync(
            ScopedPDU pdu,
            UserTarget<UdpAddress> target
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

                                processResponse(
                                        response,
                                        target.getAddress()
                                );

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
    ) {

        try {

            ResponseEvent event = snmp.send(pdu, target);

            PDU response = event.getResponse();

            if (response == null) {
                throw new SocketTimeoutException(
                        "Délai SNMP dépassé"
                );
            }

            checkResponse(response);

            processResponse(response, address, port);

            listener.onComplete();

        } catch (Exception e) {

            notifyError(e);
        }
    }


    // ============================================================
    // GETBULK : parcours synchrone
    // ============================================================

    private void startBulkSync(
            ipv4 address,
            int port,
            UserTarget<UdpAddress> target
    ) {

        try {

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
                        finished = true;
                    } else {
                        cursor = nextCursor;
                    }
                }
            }

            listener.onComplete();

        } catch (Exception e) {

            notifyError(e);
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
            UdpAddress source
    ) {

        for (VariableBinding binding : response.getVariableBindings()) {

            listener.onResponse(
                    new snmpResult(
                            defaultAddress,
                            source.getPort(),
                            binding.getOid(),
                            binding.getVariable()
                    )
            );
        }
    }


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
        //* A method to check if
        if (closed || snmp == null ) {

            throw new IllegalStateException(
                    "SNMO Session is either closed or not Initialized"
            );
        }

        if (listener == null) {

            throw new IllegalStateException(
                    "No SNMPListener assigned :/"
            );
        }

        if (oids.isEmpty()) {

            throw new IllegalStateException(
                    "No OID assigned"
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

            if (snmp != null) {
                snmp.close();
            }
        }
    }

    public boolean isClosed(){
        return closed;
    }

}

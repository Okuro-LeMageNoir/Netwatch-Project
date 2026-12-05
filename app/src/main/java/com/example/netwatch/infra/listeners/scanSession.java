package com.example.netwatch.infra.listeners;

import android.os.Handler;
import android.os.Looper;

import com.example.netwatch.dao.snmpResponseListener_Dao;
import com.example.netwatch.infra.machineFactory;
import com.example.netwatch.infra.snmpWalker;
import com.example.netwatch.infra.callbacks.scanCallback;
import com.example.netwatch.objects.Machine;
import com.example.netwatch.objects.OIDs;
import com.example.netwatch.objects.UserProfile;
import com.example.netwatch.objects.snmpResult;

import org.snmp4j.smi.OID;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Coordinates one discovery and information-collection run.
 *
 * @see UserProfile for the network and SNMPv3 credentials
 * @see machineFactory for aggregation of received variables
 * @see snmpWalker for SNMPv3 discovery and requests
 */
public class scanSession implements snmpResponseListener_Dao, AutoCloseable {

    private final UserProfile userProfile;
    private final machineFactory factory;
    private scanCallback callback;
        //? Not final for setCallback to initialize it when needed with different callbacks
    private final ExecutorService initializationExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<Exception> warnings = Collections.synchronizedList(new ArrayList<>());
    private final AtomicBoolean started = new AtomicBoolean(false);
    private final AtomicBoolean terminal = new AtomicBoolean(false);

    private volatile Status status = Status.CREATED;
    private volatile snmpWalker walker;

    public scanSession(UserProfile userProfile, machineFactory factory, scanCallback callback) {
        if (userProfile == null || factory == null || callback == null) {
            throw new IllegalArgumentException("Session arguments cannot be null");
        }
        this.userProfile = userProfile;
        this.factory = factory;
        this.callback = callback;
    }

    //? Main lifecycle methods __________________________________________

    /** Opens the session factory and starts network discovery asynchronously. */
    public void open() {
        if (!started.compareAndSet(false, true)) return;
        status = Status.OPENING;
        initializationExecutor.execute(() -> {
            try {
                walker = new snmpWalker(userProfile);
                walker.setListener(this);
                walker.setRequestType(snmpWalker.RequestType.GET);
                status = Status.DISCOVERY;
                walker.discover(true);
            } catch (Exception exception) {
                fail(exception);
            }
        });
    }

    /** Alias retained for callers that prefer an explicit start method. */
    public void start() { open(); }

    @Override
    public void close() {
        if (!terminal.compareAndSet(false, true)) return;
        status = Status.CLOSED;
        releaseResources();
    }

    //? Phase transitions and completion ________________________________

    private void onDiscoveryComplete() {
        if (terminal.get()) return;
        if (walker == null || walker.getDiscoveredTargets().isEmpty()) {
            complete();
            return;
        }
        status = Status.INFORMATION_COLLECTION;
        walker.setRequestType(snmpWalker.RequestType.GET);
        List<OID> requested = new ArrayList<>();
        requested.add(new OID(OIDs.SYS_NAME.getOid()));
        requested.add(new OID(OIDs.SYS_UP_TIME.getOid()));
        requested.add(new OID(OIDs.SYS_MEM_FREE_KB.getOid()));
        walker.setOIDs(requested);
        try {
            walker.sendMSG(true);
        } catch (Exception exception) {
            addWarning(exception);
            complete();
        }
    }

    private void onInformationCollectionComplete() { complete(); }

    private void complete() {
        if (!terminal.compareAndSet(false, true)) return;
        status = Status.COMPLETED;
        List<Machine> snapshot = factory.buildMachines();
        List<Exception> warningSnapshot = getWarnings();
        releaseResources();
        mainHandler.post(() -> callback.onCompleted(snapshot, warningSnapshot));
    }

    private void fail(Exception exception) {
        if (!terminal.compareAndSet(false, true)) return;
        status = Status.FAILED;
        releaseResources();
        mainHandler.post(() -> callback.onError(exception));
    }

    private void releaseResources() {
        initializationExecutor.shutdownNow();
        snmpWalker current = walker;
        walker = null;
        if (current != null) {
            try { current.close(); } catch (IOException exception) { addWarning(exception); }
        }
    }

    //? Listener methods _________________________________________________

    @Override
    public void onResponse(snmpResult result) {
        if (!terminal.get()) factory.addResult(result);
    }

    @Override
    public void onComplete() {
        if (terminal.get()) return;
        if (status == Status.DISCOVERY) onDiscoveryComplete();
        else if (status == Status.INFORMATION_COLLECTION) onInformationCollectionComplete();
    }

    @Override
    public void onError(Exception exception) {
        if (exception == null || terminal.get()) return;
        if (status == Status.DISCOVERY || status == Status.OPENING) fail(exception);
        else addWarning(exception);
    }

    //? Status and snapshots _____________________________________________

    public Status getStatus() { return status; }
    public List<Exception> getWarnings() {
        synchronized (warnings) { return new ArrayList<>(warnings); }
    }
    public List<Machine> getMachines() { return factory.buildMachines(); }

    private void addWarning(Exception exception) {
        synchronized (warnings) { warnings.add(exception); }
    }

    /**
     * Status : Session created but not yet opened.
     * Status : Session factory is initializing the SNMPv3 walker.
     * Status : Candidate addresses and configured UDP ports are being discovered.
     * Status : Additional configured system information is being collected from discovered agents.
     * Status : Discovery and information collection completed successfully.
     * Status : The session stopped because an unrecoverable error occurred.
     * Status : The session was explicitly closed by its owner.
     */
    public enum Status {
        CREATED,
        OPENING,
        DISCOVERY,
        INFORMATION_COLLECTION,
        COMPLETED,
        FAILED,
        CLOSED
    }
    public void setCallback(scanCallback callback) {
        if (started.get()) {
            throw new IllegalStateException("Session already started");
        }

        if (callback == null) {
            throw new IllegalArgumentException("Callback cannot be null");
        }

        this.callback = callback;
    }
}

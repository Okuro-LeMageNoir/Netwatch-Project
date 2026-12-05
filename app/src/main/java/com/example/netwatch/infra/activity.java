package com.example.netwatch.infra;

import android.util.Log;

import com.example.netwatch.infra.callbacks.scanCallback;
import com.example.netwatch.infra.listeners.scanSession;
import com.example.netwatch.objects.Machine;
import com.example.netwatch.objects.UserProfile;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class activity {

    private static volatile scanSession currentScanSession;

    /** Starts a scan; scanSession initializes and owns the SNMP walker. */
    public static synchronized scanSession launchNetworkScan(
            UserProfile userProfile,
            machineFactory factory,
            scanCallback callBack)
    {
        if (currentScanSession != null
                && currentScanSession.getStatus() != scanSession.Status.COMPLETED
                && currentScanSession.getStatus() != scanSession.Status.FAILED
                && currentScanSession.getStatus() != scanSession.Status.CLOSED) {
            return currentScanSession;
        }
        //? returns the session if it exists or is completed/has failed/closed


        currentScanSession = new scanSession(userProfile, factory, callBack);
        currentScanSession.open();
        return currentScanSession;
    }

    public static scanSession getCurrentScanSession() { return currentScanSession; }

    public static void authDeconnect(FirebaseAuth mAuth) {
        mAuth.signOut();
    }

    private static scanCallback secondaryCallBack = new scanCallback() {
        //; Used for tests only
        @Override
        public void onCompleted(List<Machine> machines, List<Exception> warnings) {
            Log.i("SNMP_TEST", "Scan completed: " + machines.size() + " machine(s) discovered.");
            for (Exception warning : warnings) {
                Log.w("SNMP_TEST", "SNMP warning: " + warning.getMessage());
            }
        }

        @Override
        public void onError(Exception exception) {
            Log.e("SNMP_TEST", "Network scan failed", exception);
        }
    };
}

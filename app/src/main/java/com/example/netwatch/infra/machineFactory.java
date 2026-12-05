package com.example.netwatch.infra;

import android.util.Log;

import com.example.netwatch.dao.machineFactory_Dao;
import com.example.netwatch.infra.data.memorySpace;
import com.example.netwatch.objects.Machine;
import com.example.netwatch.objects.OIDs;
import com.example.netwatch.objects.ipv4;
import com.example.netwatch.objects.snmpResult;

import org.snmp4j.smi.Variable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Aggregates SNMP variables by source IPv4 address and UDP port. */
public class machineFactory implements machineFactory_Dao {

    //* Attributes  _________________________________________________________
        private final Map<String, MachineData> machines = new LinkedHashMap<>();
        private static final String LOG_TAG = "SNMP_Test";
    //* =====================================================================
    @Override
    public synchronized void addResult(snmpResult result) {
        if (result == null || result.getSource() == null) return;

        String key = result.getSource().toString() + ":" + result.getPort();
        MachineData data = machines.computeIfAbsent(key, ignored ->
                new MachineData(result.getSource(), result.getPort()));

        String oid = getOIDByString(result.getOid().toString());

        if (oid == null) return;
        Variable value = result.getValue();
        Log.v( LOG_TAG,oid+"\t"+value.toString());


        if (value == null) return;

        switch (oid) {
            case "SYS_DESCR":
                data.os = value.toString();
                break;
            case "SYS_NAME":
                data.hostname = value.toString();
                Log.v( LOG_TAG,String.format("%s's hostname is : %s",result.getSource().toString(),data.hostname) );
                break;
            case "SYS_UP_TIME":
                try {
                    long ticks = value.toLong();
                    data.upTime = Duration.ofMillis(ticks * 10L);
                } catch (RuntimeException ignored) {
                    // Keep the machine record even if this variable cannot be parsed.
                }
                break;
            case "SYS_MEM_FREE_KB":
                try {

                    data.diskSpaceRemainingKB = value.toLong();
                    Log.v( LOG_TAG,"- "+value.toString() + "->" + value.toLong());
                    Log.v( LOG_TAG,String.format("%s's free space is : %s GB",result.getSource().toString(), memorySpace.KBToGB(data.diskSpaceRemainingKB)) );


                } catch (RuntimeException ignored) {
                    // Keep the machine record even if this variable cannot be parsed.
                }
                break;
            default:
                break;
        }
    }

    /** Resolves a numeric OID string to its enum constant name. */
    public static String getOIDByString(String oid) {
        if (oid == null) return null;
        for (OIDs known : OIDs.values()) {
            if (known.getOid().equals(oid)) return known.name();
        }
        return null;
    }

    @Override
    public synchronized List<Machine> buildMachines() {
        List<Machine> result = new ArrayList<>(machines.size());
        for (MachineData data : machines.values()) {
            Machine machine = new Machine(
                    data.hostname == null ? "Unknown" : data.hostname,
                    data.address,
                    data.port,
                    null,
                    null,
                    data.os == null ? "Unknown" : data.os
            );
            machine.setUpTime(data.upTime);

            machine.setMemSpaceRemainingKB(data.diskSpaceRemainingKB);
            result.add(machine);
        }
        return result;
    }

    private static final class MachineData {
        private final ipv4 address;
        private final int port;
        private String hostname;
        private String os;
        private Duration upTime;
        private Long diskSpaceRemainingKB;

        private MachineData(ipv4 address, int port) {
            this.address = address;
            this.port = port;
        }
    }
}

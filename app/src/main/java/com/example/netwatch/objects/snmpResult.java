package com.example.netwatch.objects;

import org.snmp4j.smi.OID;
import org.snmp4j.smi.Variable;

public class snmpResult {
    //* Variable    __________________
    private final ipv4 source;
    private final int port;

    private final OID oid;
    private final Variable value;
    //* ===========================

    //! Constructeur et Setters ____________________
    public snmpResult(
            ipv4 source,
            int port,
            OID oid,
            Variable value
    ) {
        this.source = source;
        this.port = port;
        this.oid = new OID(oid);
        this.value = value;
    }


    //! ==========================================

    //? Getters __________________________________
    public ipv4 getSource() {
        return source;
    }

    public int getPort() {
        return port;
    }

    public OID getOid() {
        return new OID(oid);
    }

    public Variable getValue() {
        return value;
    }

    public String getValueAsString() {
        return value.toString();
    }
    //? =================================

    @Override
    public String toString() {
        return "SnmpResult{" +
                "source=" + source +
                ", port=" + port +
                ", oid=" + oid +
                ", value=" + value +
                '}';
    }
}

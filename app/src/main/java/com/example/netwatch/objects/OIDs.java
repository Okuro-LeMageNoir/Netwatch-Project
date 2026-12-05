package com.example.netwatch.objects;


public enum OIDs {
    //? List of OIDs under SMB-II's standard.
    SYS_DESCR("1.3.6.1.2.1.1.1.0"),
        //* Gets the System's Description (and OS)
    SYS_OBJECT_ID("1.3.6.1.2.1.1.2.0"),
        //* Gets the System's ID
    SYS_UP_TIME("1.3.6.1.2.1.1.3.0"),
    SYS_CONTACT("1.3.6.1.2.1.1.4.0"),
    SYS_NAME("1.3.6.1.2.1.1.5.0"),
        //* Gets the Hostname
    SYS_LOCATION("1.3.6.1.2.1.1.6.0"),
    SYS_MEM_FREE_KB("1.3.6.1.4.1.2021.4.11.0");
        //* Net-SNMP memAvail.1: available memory space in KB (index depends on snmpd configuration)
    private final String oid;

    OIDs(String oid) {
        this.oid = oid;
    }

    public String getOid() {
        return oid;
    }

}

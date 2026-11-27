package com.example.netwatch.dao;

import com.example.netwatch.objects.ipv4;

import org.snmp4j.ScopedPDU;
import org.snmp4j.Snmp;
import org.snmp4j.security.AuthGeneric;
import org.snmp4j.security.AuthMD5;
import org.snmp4j.security.PrivacyGeneric;
import org.snmp4j.smi.OID;

import java.util.List;

public interface snmpwalker_Dao {
    //! Interface for snmpWalker object which constructer accepts a UserProfile Object
    //! and 2 variables default_privProtocol and default_authProtocol

    ScopedPDU setOID( ScopedPDU pdu, List <OID> oids);
        //* Add the OIDs given to the target PDU
        //* then return it back

    Snmp setSnmpv3(Snmp snmp, String securityName, String authPass, String privPass, Class <? extends AuthGeneric> authProtocol , Class <? extends PrivacyGeneric> privProtocol);
    Snmp setSnmpv3(Snmp snmp, String securityName, String authPass, String privPass);
        //? Returns snmpv3 object with Username and Pass (secret+auth)
        //? One version takes Auth and Privacy protcols  , Meanwhile the second takes the variables default_privProtocol and default_authProtocol

    void sendMSG(ipv4 address, boolean asynchronous);
        //? Sends the PDU to the specified IPV4 address can be asynchronous or not
    void sendMSG(ipv4 address);
        //? Default is True
    void sendMSG(boolean asynchronous);
    void sendMSG();
        //? Default address is a broadcast

}

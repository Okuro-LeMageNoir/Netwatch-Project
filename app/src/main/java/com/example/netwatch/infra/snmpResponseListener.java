package com.example.netwatch.infra;


import com.example.netwatch.objects.snmpResult;

public interface snmpResponseListener {
    //? A listener's Interface ready to be used on a snmpwalker object

    // Une variable SNMP a été reçue
    void onResponse(snmpResult result);
        //* A method for handling SNMP variables and responses
        //! Can be triggered multiple times

    void onComplete();
        //* A method for when SNMP interogations is complete.
        //* Handy for handleling GETBULK messages

    void onError(Exception exception);
        //* Handles errors (obvious enough) (ᵕ—ᴗ—)
}

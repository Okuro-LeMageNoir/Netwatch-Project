package com.example.netwatch.dao;

import com.example.netwatch.objects.snmpResult;

public interface snmpResponseListener_Dao {
    void onResponse(snmpResult result);
    void onComplete();
    void onError(Exception exception);
}

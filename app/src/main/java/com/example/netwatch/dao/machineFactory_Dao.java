package com.example.netwatch.dao;

import com.example.netwatch.objects.Machine;
import com.example.netwatch.objects.snmpResult;

import java.util.List;

public interface machineFactory_Dao {
        public void addResult(snmpResult result) ;
            //? Associates the given result with the right machine

        public List<Machine> buildMachines() ;
            //? Builds the Machine object List
            //? before returning it


}

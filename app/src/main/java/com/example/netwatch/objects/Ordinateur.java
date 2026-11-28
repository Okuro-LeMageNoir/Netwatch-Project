package com.example.netwatch.objects;


import java.util.List;

public class Ordinateur extends Machine{
    List<i_interface> interfaces ;
    public Ordinateur(String n,ipv4 add , int port, ipv4 gtw,String mac,List <i_interface> list){
        super(n,add,port,gtw,mac);
        setInterfaces(list);
    }

    public Ordinateur(String n,ipv4 add , int port, ipv4 dns , ipv4 gtw, Short temp,String mac,List <i_interface> list){
        super(n,add,port,dns,gtw,temp,mac  );
        setInterfaces(list);
    }

    private void setInterfaces(List<i_interface> interfaces) {
        this.interfaces = interfaces;
    }
}

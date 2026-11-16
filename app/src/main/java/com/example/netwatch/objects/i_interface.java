package com.example.netwatch.objects;

public class i_interface {

    //* Attributs   __________________
    String nom ;
    final ipv4 address;
    boolean etat ;
    String mac;
    int[] ports ;
    //* ===========================

    public i_interface(String n,ipv4 add, String madd, boolean st,int[] p){
        this.nom = n;
        this.address = add;
        this.etat = st;
        this. mac = madd;
        this.ports = p;
    }
}

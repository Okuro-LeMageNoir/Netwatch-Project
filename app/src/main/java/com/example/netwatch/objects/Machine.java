package com.example.netwatch.objects;

public class Machine {

    //? Default attributes  __________________________________


    //? ==================================================
    //* Attributs   _________________________________________
    private Long id;

    private  ipv4 adresse_ip , dns , pacerelle;
    private int port;
    private String nom;
    private String adresse_mac;
    private Short temperature;
    //* __________________________________________________

    //! Constructeur & Set-ers   __________________________________________________

    public Machine( String n,ipv4 add, int port, ipv4 gtw,String mac ){
        //? Default Constructor
        //? Sets-up a machine object without dns and temperature data

        setNom(n);
        setAdresse_mac(mac);
        setAdresse_ip(add);
        setPort( port );

        setPacerelle(gtw);
    }

    public Machine(String n,ipv4 add, int port,ipv4  dns , ipv4 gtw,Short temp,String mac){
        //? Sets a machine with the whole data using the default constructor + setters
        this(n,add,port,gtw,mac);
            completeData( dns,temp );

    }

    private  void completeData(ipv4 dns, Short temp){
        setDns(dns);
        setTemperature(temp);
    }

    public void setAdresse_ip(ipv4 adresse_ip) {
        this.adresse_ip = adresse_ip;
    }
    public void setDns(ipv4 dns) {
        this.dns = dns;
    }
    public void setPacerelle(ipv4 pacerelle) {
        this.pacerelle = pacerelle;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }
    public void setAdresse_mac(String adresse_mac) {
        this.adresse_mac = adresse_mac;
    }
    public void setTemperature(Short temperature) {
        this.temperature = temperature;
    }
    public void setPort(int port) { this.port = port;   }

    //! ============================================================================

    //? Getters _____________________________________________________________________

    public Long getId() {
        return id;
    }
    public ipv4 getAdresse_ip() {
        return adresse_ip;
    }
    public ipv4 getDns() {
        return dns;
    }
    public ipv4 getPacerelle() {
        return pacerelle;
    }
    public String getNom() {
        return nom;
    }
    public String getAdresse_mac() {
        return adresse_mac;
    }
    public Short getTemperature() {
        return temperature;
    }
    public int getPort() {  return port; }
    //? ============================================================================

}

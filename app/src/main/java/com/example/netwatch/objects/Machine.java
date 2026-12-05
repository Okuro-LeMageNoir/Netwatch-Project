package com.example.netwatch.objects;

import java.time.Duration;

public class Machine {

    //? Default attributes  __________________________________


    //? ==================================================
    //* Attributs   _________________________________________
    private Long id;

    private  ipv4 ipAddress, dns , gateway;
    private int port;
    private String hostname, os;
    private String macAddress;
    private Short temperature;
    private Duration upTime;
    private Long memSpaceRemainingKB;
    //* __________________________________________________

    //! Constructeur & Set-ers   __________________________________________________

    public Machine( String n,ipv4 add, int port, ipv4 gtw,String mac, String os ){
        //? Default Constructor
        //? Sets-up a machine object without dns and temperature data

        setHostname(n);
        setMacAddress(mac);
        setIpAddress(add);
        setPort( port );
        setOs(os);

        setGateway(gtw);
    }

    public Machine( String n,ipv4 add, int port, ipv4 gtw,String mac){
        this(n,add,port,gtw,mac,"Unknown");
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

    public void setIpAddress(ipv4 ipAddress) {
        this.ipAddress = ipAddress;
    }
    public void setDns(ipv4 dns) {
        this.dns = dns;
    }
    public void setGateway(ipv4 gateway) {
        this.gateway = gateway;
    }
    public void setHostname(String hostname) {
        this.hostname = hostname;
    }
    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }
    public void setTemperature(Short temperature) {
        this.temperature = temperature;
    }
    public void setPort(int port) { this.port = port;   }
    public void setOs(String os) {
        this.os = os;
    }
    public void setUpTime(Duration upTime) { this.upTime = upTime; }
    public void setMemSpaceRemainingKB(Long memSpaceRemainingKB) { this.memSpaceRemainingKB = memSpaceRemainingKB; }

    //! ============================================================================

    //? Getters _____________________________________________________________________

    public Long getId() {
        return id;
    }
    public ipv4 getIpAddress() {
        return ipAddress;
    }
    public ipv4 getDns() {
        return dns;
    }
    public ipv4 getGateway() {
        return gateway;
    }
    public String getHostname() {
        return hostname;
    }
    public String getMacAddress() {
        return macAddress;
    }
    public Short getTemperature() {
        return temperature;
    }
    public int getPort() {  return port; }
    public String getOs() {
        return os;
    }
    public Duration getUpTime() { return upTime; }
    public Long getMemSpaceRemainingKB() { return memSpaceRemainingKB; }
    //? ============================================================================

}

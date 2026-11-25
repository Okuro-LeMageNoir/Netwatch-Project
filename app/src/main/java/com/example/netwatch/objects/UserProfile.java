package com.example.netwatch.objects;


public class UserProfile {

    //? Object that contain SNMPv3 credentials for any SNMPv3 message
    //? May be stocked by the app in local of beyond :p


    //* Variables   _______________________________
    final int default_port = 161;
    private String securityName,authPass,privPass;
    private int[] ports;
    //* ========================================

    //! Constructeur et Setters ______________________
    public UserProfile(String sName,String aPass,String pPass) {
        int[] temp = {default_port};

        setSecurityName(sName);
        setAuthPass(aPass);
        setPrivPass(pPass);
        setPorts( temp );
    }

    public void setSecurityName(String securityName) {
        this.securityName = securityName;
    }

    public void setAuthPass(String authPass) {
        this.authPass = authPass;
    }

    public void setPrivPass(String privPass) {
        this.privPass = privPass;
    }

    public void setPorts(int[] ports) {
        this.ports = ports;
    }

    //! ==============================================

    //? Getters ________________________________
    public String getSecurityName() {
        return securityName;
    }

    public String getAuthPass() {
        return authPass;
    }

    public String getPrivPass() {
        return privPass;
    }

    public int[] getPorts() {
        return ports;
    }
    //? =========================================

}

package com.example.netwatch.objects;


public class UserProfile {

    //? Object that contain SNMPv3 credentials for any SNMPv3 message
    //? May be stocked by the app in local or beyond :p


    //* Variables   _______________________________
    static  int default_port = 161;
    private String securityName,authPass,privPass;
    private ipv4Network network;
    private int[] ports;
    private boolean bruteForce = false;
        //? Variable that enables associated snmpWalker
        //? to ignore networkScanner and ask every possible
        //? Address with given ports
    //* ========================================

    //! Constructor et Setters ______________________

    public UserProfile(
            String sName,
            String aPass,
            String pPass,
            ipv4Network network
    ) {
        this(sName,aPass,pPass,network,new int[]{default_port} );
    }

    public UserProfile(
            String sName,
            String aPass,
            String pPass,
            ipv4Network network,
            int[] ports
    ) {
        setSecurityName(sName);
        setAuthPass(aPass);
        setPrivPass(pPass);
        setNetwork(network);
        setPorts(ports);
    }

    public void setSecurityName(String securityName) {
        notBlankIsValid(securityName, "Security name");
        this.securityName = securityName;
    }
    public void setAuthPass(String authPass) {
        notBlankIsValid(authPass, "Authentication password");
        this.authPass = authPass;
    }
    public void setPrivPass(String privPass) {
        notBlankIsValid(privPass, "Privacy password");
        this.privPass = privPass;
    }
    public void setPorts(int[] ports) {
        portsAreValid(ports);
        this.ports = ports.clone();
    }
    public void setNetwork(ipv4Network network) {
        if (network == null) {
            throw new IllegalArgumentException("Network is null");
        }

        this.network = network;
    }
    private void setBruteForce(boolean bruteForce) {
        this.bruteForce = bruteForce;
    }
    public void toggleOnBruteForce(){
        setBruteForce( true );
    }
    public void toggleOffBruteForce(){
        setBruteForce( false );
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

        public ipv4Network getNetwork() {
            return network;
        }

        public int[] getPorts() {
            return ports.clone();
        }

        public boolean isBruteForce() {
            return bruteForce;
        }
    //? =========================================

    //; Validators  _____________________________________________________
        private static void notBlankIsValid(String value, String fieldName) {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        String.format("%s cannot be empty", fieldName)
                );
            }
        }

        private static void portsAreValid(int[] ports) {
            if (ports == null || ports.length == 0) {
                throw new IllegalArgumentException("At least one port is required");
            }

            for (int port : ports) {
                portIsValid(port);
            }
        }

        private static void portIsValid(int port) {
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException(
                        String.format("Port %d is invalid", port)
                );
            }
        }
    //; ================================================================

}

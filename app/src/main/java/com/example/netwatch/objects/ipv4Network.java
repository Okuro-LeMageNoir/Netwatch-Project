package com.example.netwatch.objects;

import java.util.ArrayList;
import java.util.List;

public class ipv4Network {

    //? Constants   _________________
    private final short maskMin = 16;
    private final short maskMax = 32;
    //? ===========================

    //* Atributes   __________________
        private String network_address;
        private short mask;
    //* ============================

    //! Constructeur & Setters   ____________________
        public ipv4Network(String network,short mask) {
            setNetwork_address(network);
            setMask(mask);
        }

    public ipv4Network(String network) {
        //? Expecting format  : X.X.X.X/Masque

        if (network == null || !network.contains("/")) {
            throw new IllegalArgumentException(
                    "Invalid Format. Expected : X.X.X.X/Mask"
            );
        }

        String[] parts = network.split("/", -1);

        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid Format ");
        }

        try {
            setMask(Short.parseShort(parts[1]));
            setNetwork_address(parts[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid Format", e);
        }
    }

    public void setNetwork_address(String network_address) {
        //? Check & normalize the network address when needed

        ipv4 address = new ipv4(network_address, null);
        long ip = ipToLong(address);
        long maskValue = getMaskValue();

        long network = ip & maskValue;

        this.network_address = longToIpv4(network).toString();
    }

    public void setMask(short mask) {
        if (mask < maskMin || mask > maskMax) {
            throw new IllegalArgumentException(
                    String.format("Mask must be set in range [%d:%d]",maskMin,maskMax)
            );
        }

        this.mask = mask;

        if (network_address != null) {
            setNetwork_address(network_address);
        }
    }

    //! =========================================

    //? Getters __________________________________

        public short getMask() {
            return mask;
        }

        private long getMaskValue() {
            if (mask == 32) {
                return 0xFFFFFFFFL;
            }

            return (0xFFFFFFFFL << (32 - mask)) & 0xFFFFFFFFL;
        }

        public String getNetwork_address() {
            return network_address;
        }

        public ipv4 getNetworkAddress() {
                //* Returns an ipv4 address as the network address
            return new ipv4(network_address, null);
        }

        public ipv4 getBroadcastAddress() {
            long broadcast = getNetworkLong() |
                    (~getMaskValue() & 0xFFFFFFFFL);

            return longToIpv4(broadcast);
        }

        private ipv4 getFirstAddress() {
            //? First useable address

            long firstAdd = getNetworkLong();

            if (mask <= 30) {
                //* imagine having usable addresses at mask +31...
                //* Me neither xD
                firstAdd++;
            }

            return longToIpv4(firstAdd);
        }

        private ipv4 getLastAddress() {
            //? Last useable ip address

            long lastAdd = ipToLong(getBroadcastAddress());

            if (mask <= 30) {
                lastAdd--;
            }

            return longToIpv4(lastAdd);
        }


    public  ipv4[] getRangeArray(){
                //? Returns an array containing the first and last ip address
                return new ipv4[]{
                        getFirstAddress(),
                        getLastAddress()
                };
        }

        private long getNetworkLong() {
            return ipToLong(new ipv4(network_address, null));
        }



        private static long ipToLong(ipv4 address) {
            long result = 0;

            for (Short octet : address.getAddress()) {
                result = (result << 8) | octet;
            }

            return result;
        }

        private static ipv4 longToIpv4(long value) {
            Short[] address = new Short[4];

            for (int i = 3; i >= 0; i--) {
                address[i] = (short) (value & 0xFF);
                value >>= 8;
            }

            return new ipv4(address, null);
        }

    public long getAddressCount() {
        //? Returns the number of useable address within the network

        ipv4[] range = getRangeArray();

        return ipToLong(range[1]) - ipToLong(range[0]) + 1;
    }

    //? ======================================================
}

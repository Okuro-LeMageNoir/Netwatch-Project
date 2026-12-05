package com.example.netwatch.objects;

import org.apache.commons.lang3.StringUtils;

import androidx.annotation.NonNull;

import java.util.Arrays;
import java.util.stream.Collectors;


//* Record pour stocker les addresses Ip

public record ipv4(Short[] address, Short mask) {
    //! Constructor and Setters ______________________
    public ipv4(String add,Short mask) {
        this(split_ip(add),
                mask);
    }
    public ipv4(Short[] address, Short mask) {
        addressIsValid( address );
        maskIsValid(mask);

        for (Short octet : address) {
            byteIsValid(octet);
        }


        this.address = address.clone();
        this.mask = mask;
    }


    //! ==========================================

    //? Methodes    ________________________________________________________________
    private static Short[] split_ip(String ip) {
        //? Static method to parse the ip address given to the constructor_________
        addressIsValid(ip);
        //* Variables   _______________________________
        String[] ip_splited = ip.split("\\.", -1);
        Short[] result = new Short[4];
        //* ========================================

        try
        {
            for (int i = 0; i < result.length; i++) {
                short octet = Short.parseShort(ip_splited[i]);
                byteIsValid(octet);

                result[i] = octet;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("IPv4 address  invalid", e);
        }

        return result;
    }

    public Short[] getAddress(){
        return  this.address;
    }
    @Override
    public Short[] address() {
        return address.clone();
        //? Returns the ip address as an array
    }
    public Short getMask(){
        return this.mask;
    }

    @NonNull
    @Override
    public String toString() {
        //String str = String.join(this.getAddress().toString(), ".");
        String str = Arrays.stream(getAddress() )
                                .map(String::valueOf)
                                .collect( Collectors.joining(".") );
        //; passe le tableau en format X.X.X.X et en String

        return this.getMask() == null ? str : str+"/"+this.getMask() ;
    }

    //? ===========================================================================

    //; Validators  ______________________________________________________________
        private static void byteIsValid(short octet) {
            if (octet < 0 || octet > 255) {
                throw new IllegalArgumentException( String.format("Byte %d  is invalid", octet ) );
            }
        }

        private static void addressIsValid(String ip) {
            String[] ip_splited = ip.split("\\.", -1);
            if (ip == null || ip_splited.length != 4) {
                throw new IllegalArgumentException("IPv4 address invalid");
            }
        }
        private static void addressIsValid(Short[] ip_splited){
            addressIsValid( StringUtils.joinWith(".",ip_splited) );
        }

        private static void maskIsValid(Short mask) {
            if (mask != null && (mask < 0 || mask > 32)) {
                throw new IllegalArgumentException("Masque IPv4 invalide");
            }
        }
    //; ========================================================================
}

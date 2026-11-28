package com.example.netwatch.objects;

import org.apache.commons.lang3.StringUtils;

import androidx.annotation.NonNull;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.stream.Collectors;


//* Record pour stocker les addresses Ip

public record ipv4(Short[] address, Short mask) {
    public ipv4(String add,Short mask) {
        this(split_ip(add),
                mask);
    }
    public ipv4(Short[] address,Short mask){
        this.address      = address;
        this.mask           = mask;
    }

    //? Methodes    ________________________________________________________________
    private static Short[] split_ip(String ip){
        //? Methode statique pour parse l'adresse IP dans le constructeur _________
        //* Variables   _________________
        Short[] result = new Short[4];
        //* ===========================
        int count = StringUtils.countMatches(ip,".");
        if   (count== 3 ){
            String[] ip_splited = ip.split("\\.");

            for(int i = 0 ; i < result.length; i++){
                result[i] = Short.parseShort( ip_splited[i] );
            }

        }else throw new IllegalArgumentException("Adresse Ipv4 Invalide");

        return  result ;
    }

    public Short[] getAddress(){
        return  this.address;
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

        return str+"/"+this.getMask().toString();
    }

    //? ===========================================================================
}

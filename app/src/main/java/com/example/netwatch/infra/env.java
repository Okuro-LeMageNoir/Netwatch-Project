package com.example.netwatch.infra;

public class env {

    private env(){}

    static public String required(String str){
        String value = System.getenv(str);
        if (!exists(value)){
            throw new IllegalArgumentException("La variable d environnement " + str + " n existe pas");
        }
        else return value;
    }

    static private boolean exists(String str){
        return str != null ;
    }
}

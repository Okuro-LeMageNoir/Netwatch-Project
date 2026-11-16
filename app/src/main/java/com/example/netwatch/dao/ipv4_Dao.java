package com.example.netwatch.dao;

import com.example.netwatch.objects.ipv4;

public interface ipv4_Dao {
    ipv4 creer(String addresse,Short mask);
    ipv4 creer(Short[] addresse,Short mask);
        //> On crée un adresse IPV4 , la classe de l'objet de sortie n'est pas optionnel


}

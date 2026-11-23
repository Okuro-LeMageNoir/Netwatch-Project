package com.example.netwatch.infra;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class activity {

    public static void authDeconnect(FirebaseAuth mAuth){
        mAuth.signOut();;
    }



}

package com.example.netwatch;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.netwatch.infra.couleur;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.OAuthProvider;
import com.google.firebase.auth.AuthResult;

public class MainActivity extends AppCompatActivity {

    //* Variables for Methodes  ________________________________________
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private Class <?> Authentification_page     = Authentification.class;
    private Class <?> Main_page                        = HomePage.class;

    //* =============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            return insets;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() == null) {
            //! If the user is not Authenticated
            jumpPage( Authentification_page);
        }
        else {
            //* If the User is Authenticated
            jumpPage(Main_page);
        }
    }

    public void jumpPage(Class <?> nextPage){
        //* Class <?> pour prendre n'importe quel page en classe.
        // Ouverture vers la prochaine page (Auth)  ______________________________________________
        Intent nextScreen = new Intent(this, nextPage);

        startActivity(nextScreen);
    }

}
package com.example.netwatch;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.netwatch.infra.activity;
import com.google.firebase.auth.FirebaseAuth;

public class HomePage extends AppCompatActivity {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private String userEmail ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_home_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            //userEmail = getIntent().getStringExtra("userEmail")
            userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            setUserInfo((userEmail));

            return insets;
        });
    }


    //! Fonctions   _________________________________

    public void homeButtons(View Button){
        String option = (String) Button.getTag() ;
        // On chope ce qu'il y a dans l'attribut description

        switch (option){
            //switch case en fonction :
            case "disconnect":
                activity.authDeconnect(FirebaseAuth.getInstance());
                //Intent nextScreen = new Intent(this, Authentification.class);
                Toast.makeText(this, "Déconection Reussie", Toast.LENGTH_SHORT).show();
                finish();
                break;
            //? ================================================================
            default:
                throw new IllegalStateException("Unexpected value: " + option);
        }
    }

    private void setUserInfo(String userEmail){
        TextView textview = findViewById(R.id.username);
        textview.setText(userEmail);
    }
    //! ___________________________________________
}
package com.example.netwatch;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.OAuthProvider;

import java.lang.reflect.Type;

public class Authentification extends AppCompatActivity {

    //* Variable pour l'Authentification __________________________
    private FirebaseAuth mAuth;
    private final Class <?> nextJump = HomePage.class;
    //* =====================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_authentification);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            //? initialisation de  mAuth    __________________________________
            mAuth = FirebaseAuth.getInstance();
            //; Récupère l'instance d'auth Firebase du projet.
            //? =======================================================

            return insets;
        });

        }

    @Override
    public void onStart() {
        super.onStart();
        //* Si jamais :/
    }

    public void clickButton(View Button){
        String option = (String) Button.getTag() ;
        // On chope ce qu'il y a dans l'attribut description

        switch (option){
            //switch case en fonction :
            case "github":
                innitAuth("github.com");
                break;
                //? ================================================================
            default:
                throw new IllegalStateException("Unexpected value: " + option);
        }

    }

    public Intent sautHome(Class <?> page, String email,String uid){
        //* Class <?> pour prendre n'importe quel page en classe.
        // Ouverture vers la prochaine page (Home)  ______________________________________________
        Intent nextScreen = new Intent(getApplicationContext(), page);

        // Partage du contenue de la variable login sous le non username _________________________
        nextScreen.putExtra("userEmail", email);
        nextScreen.putExtra("userUid",uid);

        return nextScreen;
    }
    public void innitAuth(String providerId){
        //? Innitie l'authentification a travers le provider ______________________
        OAuthProvider.Builder provider = OAuthProvider.newBuilder(providerId);

        mAuth.startActivityForSignInWithProvider(this, provider.build())
                .addOnSuccessListener(authResult -> {

                    FirebaseUser user = mAuth.getCurrentUser();

                    if (user != null) {

                        String uid = user.getUid();
                        String email = user.getEmail();

                        // Authentification réussie
                        // Redirection vers l'écran principal
                        String extra = "ദ്ദി(˵ •̀ ᴗ - ˵ ) ✧";
                        Log.d("auth",String.format("[%s\tconnecté en tant que\t%s\t-\t%s \n",
                                extra,
                                email,
                                uid));
                        //? Saut vers la prochaine activité ___________________________________
                            startActivity( sautHome(nextJump, email,uid ) );
                            //finish(); //peut permettre de revenir sur Main activity
                        //? ================================================================
                    }

                })
                .addOnFailureListener(e -> {

                    // Authentification échouée
                    Log.i("AUTH_TEST",e.toString());

                });
    }

}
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netwatch.infra.activity;
import com.example.netwatch.infra.adapters.adapter_machine;
import com.example.netwatch.infra.snmpWalker;
import com.example.netwatch.objects.Machine;
import com.example.netwatch.objects.UserProfile;
import com.example.netwatch.objects.ipv4;
import com.example.netwatch.objects.ipv4Network;
import com.google.firebase.auth.FirebaseAuth;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
            testmachine();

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

    private void testmachine(){
        ipv4 adress = new ipv4("10.0.0.10",Short.valueOf((short) 24) );
        ipv4 gateway = new ipv4("10.0.0.1",Short.valueOf((short) 24) );

        Machine m1 = new Machine( "HostTest",adress,116,gateway,"10AC-10F");
        List <Machine> machineList =  new ArrayList<>(10);

        RecyclerView recyV =  findViewById(R.id.MachineList);
        adapter_machine adapter = new adapter_machine(machineList);

        for (int i = 0; i <10; i++) {
            adapter.machineAdd(List.of(m1));
        }

        recyV.setLayoutManager(new LinearLayoutManager(this)) ;
        recyV.setAdapter(adapter);

    }
    private void setProfile(){
        ipv4Network network = new ipv4Network("192.168.40.0",(short) 24 );
        UserProfile profile = new UserProfile("10H","m00n-guardian","sun-guardian", network);
        try {
            snmpWalker walker = new snmpWalker(profile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
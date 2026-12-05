package com.example.netwatch;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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
import com.example.netwatch.infra.callbacks.scanCallback;
import com.example.netwatch.infra.listeners.scanSession;
import com.example.netwatch.infra.machineFactory;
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
    //* Attributes  ______________________________
    private final String LOG_TAG = "SNMP_Test";
    private String userEmail ;

    private List <Machine> machineList;
    private RecyclerView recyV;
    private adapter_machine adapter;

    private scanSession activeSession;
    private boolean scanRunning = false;
    private View activeSearchButton;
    //* ===========================================

    //! Setters ______________________________________________________

    public void setMachineList(List<Machine> machineList) {
        this.machineList = machineList;
    }

    public void setRecyV(RecyclerView recyV) {
        this.recyV = recyV;
    }

    public void setAdapter(adapter_machine adapter) {
        this.adapter = adapter;
    }

    //! ==============================================================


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
            //testmachine();

            return insets;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        //! Setting the adapter into the recyclerView (it will be updated by the search Button)
            setMachineList( new ArrayList<>(10) );
            RecyclerView tempRecyclerView   =   findViewById(R.id.MachineList);
            adapter_machine tempAdapter     = new adapter_machine(this.machineList);
        //! ===================================================================================

        setRecyV(tempRecyclerView);
        setAdapter(tempAdapter);

        recyV.setLayoutManager(new LinearLayoutManager(this)) ;
        recyV.setAdapter(adapter);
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
            case "search":
                setProfile( Button );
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
    private void setProfile(View searchButton){

        if (scanRunning){return;}   //Cancel the process if a search is already running :p
        //? Lock the search button  __________
            scanRunning = true;
            activeSearchButton = searchButton;
            searchButton.setEnabled(false);
        //? ===================================


        ipv4Network network = new ipv4Network("10.200.0.0",(short) 24 );
        UserProfile profile = new UserProfile("10H","m00n-guardian","sun-guardian", network);
        machineFactory factory = new machineFactory();


        try {
            Log.i(LOG_TAG,"Starting the Scan");
            activeSession = activity.launchNetworkScan(profile, factory, homeCallBack);
            activeSession.start(); //! No need to close , it will be by the callback

        } catch (Exception e) {
            Log.e(LOG_TAG, "Unable to start network scan", e);
            finishScan();
        }


    }

    //? Callback section _____________________________________
    /**Callback fonction that fills the machineList after the scan is completed */
    private final scanCallback homeCallBack = new scanCallback() {
        //? Setting a call-back for asynchronous task :/ (else can't fill the machineList array)
        @Override
        public void onCompleted(List<Machine> machines, List<Exception> warnings) {

            //? Update the local machine list
            machineList.clear();
            machineList.addAll(machines);

            //? Refresh the RecyclerView
            adapter.setMachineList(machineList);
            adapter.notifyDataSetChanged();

            //? Log eventual SNMP warnings
            for (Exception warning : warnings) {
                Log.w(LOG_TAG, "SNMP warning: " + warning.getMessage());
            }

            Log.d(LOG_TAG, "Scan completed: " + machines.size() + " machine(s).");
            Log.i(LOG_TAG,machines.toString());

            //? Close session and unlock button
            finishScan();
        }

        @Override
        public void onError(Exception exception) {

            Log.e(LOG_TAG, "Network scan failed", exception);

            Toast.makeText(
                    HomePage.this,
                    "Network scan failed",
                    Toast.LENGTH_SHORT
            ).show();

            //? Close session and unlock button
            finishScan();
        }
    };

    private void finishScan() {
        //? Close the active session if there is one
        if (activeSession != null) {
            activeSession.close();
            activeSession = null;
        }

        //? Reset scan state
        scanRunning = false;

        //? Unlock the search button that activated the setProfile method
        if (activeSearchButton != null) {
            activeSearchButton.setEnabled(true);
            activeSearchButton = null;
        }
    }

}
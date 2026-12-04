package com.example.tp9;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LecteurActivity extends AppCompatActivity {

    private LecteurService lecteurService;   // acces aux methodes du service
    private boolean liaisonDemandee = false; // bindService() a ete appele
    private boolean connecte = false;        // la connexion est effectivement etablie

    private Button btnPlay;
    private Button btnPause;

    // Methodes appelees quand l'activite se connecte / se deconnecte du service
    private final ServiceConnection connexion = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // Recuperer la reference au service a travers le binder
            LecteurService.LecteurBinder binder = (LecteurService.LecteurBinder) service;
            lecteurService = binder.getService();
            connecte = true;
            btnPlay.setEnabled(true);
            btnPause.setEnabled(true);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            // Perte inattendue de la connexion (ex : le service a plante)
            lecteurService = null;
            connecte = false;
            btnPlay.setEnabled(false);
            btnPause.setEnabled(false);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lecteur);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnPlay = findViewById(R.id.btnPlay);
        btnPause = findViewById(R.id.btnPause);

        // Desactives tant que le service n'est pas connecte
        btnPlay.setEnabled(false);
        btnPause.setEnabled(false);

        btnPlay.setOnClickListener(v -> {
            if (connecte && lecteurService != null) {
                lecteurService.demarrerLecture();
            }
        });

        btnPause.setOnClickListener(v -> {
            if (connecte && lecteurService != null) {
                lecteurService.mettreEnPause();
            }
        });
    }

    // Q7 : demander la liaison avec le service
    @Override
    protected void onStart() {
        super.onStart();
        Intent intent = new Intent(this, LecteurService.class);
        liaisonDemandee = bindService(intent, connexion, Context.BIND_AUTO_CREATE);
    }

    // Q8 : liberer la liaison (le service lie est detruit quand plus personne n'y est lie)
    @Override
    protected void onStop() {
        super.onStop();
        if (liaisonDemandee) {
            unbindService(connexion);
        }
        liaisonDemandee = false;
        connecte = false;
        lecteurService = null;
        btnPlay.setEnabled(false);
        btnPause.setEnabled(false);
    }
}

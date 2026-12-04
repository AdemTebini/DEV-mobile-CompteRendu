
package com.example.tp7;

import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Récupération du composant
        tvWelcome = findViewById(R.id.tvWelcome);

        // Récupération des données depuis Intent
        Intent intent = getIntent();

        String lastname = intent.getStringExtra("lastname");
        String firstname = intent.getStringExtra("firstname");

        // Affichage du message de bienvenue
        if (lastname != null && firstname != null) {

            tvWelcome.setText(
                    "Bienvenue " + lastname + " " + firstname
            );

        } else {

            tvWelcome.setText("Welcome");
        }
    }
}

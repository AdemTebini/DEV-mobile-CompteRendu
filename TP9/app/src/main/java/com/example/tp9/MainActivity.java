package com.example.tp9;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Q4 : attribut constant contenant l'URL du fichier a telecharger
    private static final String FILE_URL =
            "https://archive.org/download/a_20251116_202511/a.mp3";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Android 13+ : demander la permission d'afficher les notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }

        Button btnDownload = findViewById(R.id.btnDownload);

        btnDownload.setOnClickListener(v -> {

            // 1) Pas d'internet -> Toast d'erreur
            if (!internetDisponible()) {
                Toast.makeText(this, "Pas de connexion Internet", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2) Internet OK -> Toast + demarrage du service au premier plan
            Toast.makeText(this, "Téléchargement lancé...", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, DownloadService.class);
            intent.putExtra("fileUrl", FILE_URL);
            ContextCompat.startForegroundService(this, intent);
        });
    }

    // Verifie si l'appareil a une connexion internet active
    private boolean internetDisponible() {

        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return false;
        }

        Network reseau = cm.getActiveNetwork();
        if (reseau == null) {
            return false;
        }

        NetworkCapabilities capacites = cm.getNetworkCapabilities(reseau);
        return capacites != null
                && capacites.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}

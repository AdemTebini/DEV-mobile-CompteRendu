package com.example.spotytn;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Écran 1 : Authentification (Login), comme le TP7
public class MainActivity extends AppCompatActivity {

    private MonOpenHelper monHelper;
    private SQLiteDatabase db;

    private EditText etEmailLogin, etPasswordLogin;
    private Button btnLogin;
    private TextView tvRegisterNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si l'utilisateur est déjà connecté (SharedPreferences), on va directement à l'accueil
        SharedPreferences prefs = getSharedPreferences("SpotyPrefs", MODE_PRIVATE);
        if (prefs.contains("email")) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        monHelper = new MonOpenHelper(this);
        db = monHelper.getReadableDatabase();

        etEmailLogin = findViewById(R.id.etEmailLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterNow = findViewById(R.id.tvRegisterNow);

        // Données reçues depuis InscriActivity (intent explicite + putExtra)
        Intent intent = getIntent();
        String email = intent.getStringExtra("email");
        String password = intent.getStringExtra("password");
        if (email != null) {
            etEmailLogin.setText(email);
        }
        if (password != null) {
            etPasswordLogin.setText(password);
        }

        // Aller vers l'inscription (intent explicite)
        tvRegisterNow.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, InscriActivity.class)));

        btnLogin.setOnClickListener(v -> login());
    }

    private void login() {

        String email = etEmailLogin.getText().toString().trim();
        String password = etPasswordLogin.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = MonOpenHelper.getUser(db, email);

        if (user == null) {
            Toast.makeText(this, "Email introuvable", Toast.LENGTH_SHORT).show();
        } else if (!user.getPassword().equals(password)) {
            Toast.makeText(this, "Mot de passe incorrect", Toast.LENGTH_SHORT).show();
        } else {
            // On garde l'utilisateur connecté dans les SharedPreferences
            SharedPreferences prefs = getSharedPreferences("SpotyPrefs", MODE_PRIVATE);
            prefs.edit()
                    .putString("email", user.getEmail())
                    .putString("firstname", user.getFirstname())
                    .apply();

            Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show();
            // Les 2 "flags" ferment tous les écrans ouverts (login, inscription)
            // pour ne pas revenir au login avec le bouton "retour"
            Intent homeIntent = new Intent(this, HomeActivity.class);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(homeIntent);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (monHelper != null) {
            monHelper.close();
        }
    }
}

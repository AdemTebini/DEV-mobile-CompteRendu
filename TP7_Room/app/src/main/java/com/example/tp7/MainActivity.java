
package com.example.tp7;

import android.os.Bundle;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private AppDatabase appDatabase;
    private UserDao userDao;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private EditText etEmailLogin, etPasswordLogin;
    private Button btnLogin;
    private TextView tvRegisterNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Création de la base de données Room
        appDatabase = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "mydb_room.db"
        ).build();

        userDao = appDatabase.userDao();

        // Récupération des composants
        etEmailLogin = findViewById(R.id.etEmailLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);

        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterNow = findViewById(R.id.tvRegisterNow);

        // Récupération des données après inscription
        Intent intent = getIntent();

        String email = intent.getStringExtra("email");
        String password = intent.getStringExtra("password");

        if (email != null) {
            etEmailLogin.setText(email);
        }

        if (password != null) {
            etPasswordLogin.setText(password);
        }

        // Navigation vers InscriActivity
        tvRegisterNow.setOnClickListener(v -> {

            Intent registerIntent = new Intent(
                    MainActivity.this,
                    InscriActivity.class
            );

            startActivity(registerIntent);
        });

        // Action du bouton Login
        btnLogin.setOnClickListener(v -> {

            // Récupération des données
            String emailLogin =
                    etEmailLogin.getText().toString().trim();

            String passwordLogin =
                    etPasswordLogin.getText().toString();

            // Vérification des champs vides
            if (emailLogin.equals("") ||
                    passwordLogin.equals("")) {

                Toast.makeText(
                        MainActivity.this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Recherche dans Room en arrière-plan
            executor.execute(() -> {

                User user = userDao.getUser(emailLogin);

                // Retour au thread principal
                runOnUiThread(() -> {

                    // Cas 1 : Email inexistant
                    if (user == null) {

                        Toast.makeText(
                                MainActivity.this,
                                "Email not found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    // Cas 2 : Mot de passe incorrect
                    else if (!user.getPassword().equals(passwordLogin)) {

                        Toast.makeText(
                                MainActivity.this,
                                "Wrong password",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    // Cas 3 : Authentification réussie
                    else {

                        Toast.makeText(
                                MainActivity.this,
                                "Login successful",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent homeIntent = new Intent(
                                MainActivity.this,
                                HomeActivity.class
                        );

                        homeIntent.putExtra(
                                "lastname",
                                user.getLastname()
                        );

                        homeIntent.putExtra(
                                "firstname",
                                user.getFirstname()
                        );

                        startActivity(homeIntent);
                    }
                });
            });
        });

        // Gestion des marges système
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}


package com.example.tp7;

import android.os.Bundle;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InscriActivity extends AppCompatActivity {

    private AppDatabase appDatabase;
    private UserDao userDao;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private EditText etFirstname, etLastname, etEmail, etPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inscri);

        // Création de la base de données Room
        appDatabase = Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "mydb_room.db"
        ).build();

        userDao = appDatabase.userDao();

        // Récupération des composants
        etFirstname = findViewById(R.id.etFirstname);
        etLastname = findViewById(R.id.etLastname);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnRegister = findViewById(R.id.btnRegister);

        // Action du bouton Register
        btnRegister.setOnClickListener(v -> {

            // Récupération des données
            String firstname = etFirstname.getText().toString().trim();
            String lastname = etLastname.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            // Vérification des champs vides
            if (firstname.equals("") ||
                    lastname.equals("") ||
                    email.equals("") ||
                    password.equals("")) {

                Toast.makeText(this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Opérations Room dans un Background Thread
            executor.execute(() -> {

                // Vérification de l'existence de l'email
                User existingUser = userDao.getUser(email);

                if (existingUser != null) {

                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                "Email already exists",
                                Toast.LENGTH_SHORT).show();
                    });

                } else {

                    // Création d'un nouvel utilisateur
                    User user = new User(
                            email,
                            firstname,
                            lastname,
                            password
                    );

                    // Insertion dans Room
                    long result = userDao.addUser(user);

                    runOnUiThread(() -> {

                        if (result != -1) {

                            Toast.makeText(this,
                                    "Registration successful",
                                    Toast.LENGTH_SHORT).show();

                            // Retour vers MainActivity
                            Intent intent = new Intent(
                                    InscriActivity.this,
                                    MainActivity.class
                            );

                            intent.putExtra("email", email);
                            intent.putExtra("password", password);

                            startActivity(intent);
                            finish();

                        } else {

                            Toast.makeText(this,
                                    "Registration failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        });

        // Gestion des marges système
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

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

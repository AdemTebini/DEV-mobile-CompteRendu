package com.example.spotytn;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Écran 2 : Inscription, comme le TP7
public class InscriActivity extends AppCompatActivity {

    private MonOpenHelper monHelper;
    private SQLiteDatabase db;

    private EditText etFirstname, etLastname, etEmail, etPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inscri);

        monHelper = new MonOpenHelper(this);
        db = monHelper.getWritableDatabase();

        etFirstname = findViewById(R.id.etFirstname);
        etLastname = findViewById(R.id.etLastname);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> register());
    }

    private void register() {

        String firstname = etFirstname.getText().toString().trim();
        String lastname = etLastname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (firstname.isEmpty() || lastname.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (MonOpenHelper.getUser(db, email) != null) {
            Toast.makeText(this, "Cet email existe déjà", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(email, firstname, lastname, password);
        int result = MonOpenHelper.addUser(db, user);

        if (result == 1) {
            Toast.makeText(this, "Inscription réussie", Toast.LENGTH_SHORT).show();

            // Retour au login avec l'email et le mot de passe (intent explicite + putExtra)
            Intent intent = new Intent(InscriActivity.this, MainActivity.class);
            intent.putExtra("email", email);
            intent.putExtra("password", password);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erreur d'inscription", Toast.LENGTH_SHORT).show();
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

package com.example.tp8_1;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InscriActivity extends AppCompatActivity {

    private EditText etFirstname, etLastname, etEmail, etPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inscri);

        etFirstname = findViewById(R.id.etFirstname);
        etLastname = findViewById(R.id.etLastname);
        etEmail = findViewById(R.id.etEmailInscri);
        etPassword = findViewById(R.id.etPasswordInscri);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> registerAction());
    }

    private boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    private void registerAction() {
        String firstname = etFirstname.getText().toString().trim();
        String lastname = etLastname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (firstname.isEmpty() || lastname.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs !", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isConnected()) {
            Toast.makeText(this, "Aucune connexion Internet !", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        User user = new User(email, firstname, lastname, password);

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        Call<ServerResponse> call = apiService.registerUser(user);

        call.enqueue(new Callback<ServerResponse>() {
            @Override
            public void onFailure(Call<ServerResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(InscriActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }

            @Override
            public void onResponse(Call<ServerResponse> call, Response<ServerResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    String msg = response.body().getMessage();
                    Toast.makeText(InscriActivity.this, msg, Toast.LENGTH_LONG).show();

                    // Code à compléter
                    if (response.body().getStatus().equals("success")) {
                        Intent intent = new Intent(InscriActivity.this, MainActivity.class);
                        intent.putExtra("email", email);
                        intent.putExtra("pwd", password);
                        startActivity(intent);
                        finish();
                    }
                } else {
                    Toast.makeText(InscriActivity.this, "Registration error!", Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
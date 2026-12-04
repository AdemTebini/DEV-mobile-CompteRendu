package com.example.tp8_1;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etEmail = findViewById(R.id.etEmailLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterNow = findViewById(R.id.tvRegisterNow);

        // تعمير الحقول أوتوماتيكيا إذا المستخدم جاي من صفحة التسجيل
        Intent incomingIntent = getIntent();
        if (incomingIntent != null && incomingIntent.hasExtra("email") && incomingIntent.hasExtra("pwd")) {
            etEmail.setText(incomingIntent.getStringExtra("email"));
            etPassword.setText(incomingIntent.getStringExtra("pwd"));
        }

        // السؤال 3: التنقل لصفحة InscriActivity
        tvRegisterNow.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InscriActivity.class);
            startActivity(intent);
        });

        // السؤال 15: زر الدخول
        btnLogin.setOnClickListener(v -> loginAction());
    }

    private boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnected();
    }

    private void loginAction() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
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

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        LoginRequest loginRequest = new LoginRequest(email, password);
        Call<ServerResponse> call = apiService.getUser(loginRequest);

        call.enqueue(new Callback<ServerResponse>() {
            @Override
            public void onFailure(Call<ServerResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(MainActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }

            @Override
            public void onResponse(Call<ServerResponse> call, Response<ServerResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    String msg = response.body().getMessage();
                    Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();

                    // Code à compléter
                    if (response.body().getStatus().equals("success")) {
                        User loggedUser = response.body().getUser();
                        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                        if (loggedUser != null) {
                            intent.putExtra("firstname", loggedUser.getFirstname());
                            intent.putExtra("lastname", loggedUser.getLastname());
                        }
                        startActivity(intent);
                        finish();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "login error!", Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
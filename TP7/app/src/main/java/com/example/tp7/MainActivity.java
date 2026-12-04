
package com.example.tp7;

import android.os.Bundle;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.widget.EditText;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private MonOpenHelper monHelper = null;
    private SQLiteDatabase db = null;

    private EditText etEmailLogin;
    private EditText etPasswordLogin;

    private Button btnLogin;
    private TextView tvRegisterNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        monHelper = new MonOpenHelper(this);
        db = monHelper.getReadableDatabase();

        etEmailLogin = findViewById(R.id.etEmailLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);

        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterNow = findViewById(R.id.tvRegisterNow);

        Intent intent = getIntent();

        String email = intent.getStringExtra("email");
        String password = intent.getStringExtra("password");

        if (email != null) {
            etEmailLogin.setText(email);
        }

        if (password != null) {
            etPasswordLogin.setText(password);
        }

        tvRegisterNow.setOnClickListener(v -> {

            Intent registerIntent = new Intent(
                    MainActivity.this,
                    InscriActivity.class
            );

            startActivity(registerIntent);
        });

        btnLogin.setOnClickListener(v -> {

            String emailLogin = etEmailLogin.getText().toString().trim();

            String passwordLogin = etPasswordLogin.getText().toString();

            if (emailLogin.equals("") || passwordLogin.equals("")) {

                Toast.makeText(
                        MainActivity.this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            User user = MonOpenHelper.getUser(db, emailLogin);

            if (user == null) {

                Toast.makeText(
                        MainActivity.this,
                        "Email not found",
                        Toast.LENGTH_SHORT
                ).show();

            }

            else if (!user.getPassword().equals(passwordLogin)) {

                Toast.makeText(
                        MainActivity.this,
                        "Wrong password",
                        Toast.LENGTH_SHORT
                ).show();

            }

            else {

                Toast.makeText(
                        MainActivity.this,
                        "Login successful",
                        Toast.LENGTH_SHORT
                ).show();

                SharedPreferences preferences =
                        getSharedPreferences("MyPrefs", MODE_PRIVATE);

                SharedPreferences.Editor editor = preferences.edit();

                editor.putString("firstname", user.getFirstname());
                editor.putString("lastname", user.getLastname());

                editor.apply();

                Intent homeIntent = new Intent(
                        MainActivity.this,
                        HomeActivity.class
                );


                startActivity(homeIntent);
            }
        });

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

        if (db != null && db.isOpen()) {
            db.close();
        }

        if (monHelper != null) {
            monHelper.close();
        }
    }
}

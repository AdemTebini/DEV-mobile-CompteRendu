package com.example.tp8_1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);

        Intent intent = getIntent();
        if (intent != null) {
            String firstname = intent.getStringExtra("firstname");
            String lastname = intent.getStringExtra("lastname");
            if (firstname != null && lastname != null) {
                tvWelcome.setText("Welcome " + firstname + " " + lastname);
            }
        }
    }
}
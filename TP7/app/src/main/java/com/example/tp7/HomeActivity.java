
package com.example.tp7;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.TextView;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences preferences =
                getSharedPreferences("MyPrefs", MODE_PRIVATE);

        if (!preferences.contains("firstname") ||
                !preferences.contains("lastname")) {

            Intent intent = new Intent(
                    HomeActivity.this,
                    MainActivity.class
            );

            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_home);
        String firstname = preferences.getString("firstname", "");
        String lastname = preferences.getString("lastname", "");
        tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText(
                "Bienvenue " + lastname + " " + firstname
        );


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.action_logout) {

            SharedPreferences preferences =
                    getSharedPreferences("MyPrefs", MODE_PRIVATE);

            preferences.edit().clear().apply();
            finishAffinity();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}

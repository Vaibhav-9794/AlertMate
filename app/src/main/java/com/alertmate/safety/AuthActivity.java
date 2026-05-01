package com.alertmate.safety;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AuthActivity extends AppCompatActivity {

    EditText etName;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        etName = findViewById(R.id.etName);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter your name!", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("AlertMatePrefs", MODE_PRIVATE);
            prefs.edit().putBoolean("isLoggedIn", true).apply();

            Toast.makeText(this, "Welcome " + name + " ✅", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(AuthActivity.this, MainActivity.class));
            finish();
        });
    }
}

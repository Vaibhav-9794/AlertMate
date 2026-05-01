package com.alertmate.safety;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyContactsActivity extends AppCompatActivity {

    EditText etPrimary, etSecondary;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contacts);

        // ✅ Input Fields
        etPrimary = findViewById(R.id.etPrimary);
        etSecondary = findViewById(R.id.etSecondary);

        // ✅ Save Button
        btnSave = findViewById(R.id.btnSaveContacts);

        // ✅ SharedPreferences
        SharedPreferences prefs =
                getSharedPreferences("AlertMatePrefs", MODE_PRIVATE);

        // ✅ Load Old Saved Contacts
        etPrimary.setText(prefs.getString("primary_contact", ""));
        etSecondary.setText(prefs.getString("secondary_contact", ""));

        // ✅ Save Contacts Button Click
        btnSave.setOnClickListener(v -> {

            String primary = etPrimary.getText().toString().trim();
            String secondary = etSecondary.getText().toString().trim();

            // ✅ Validation
            if (primary.isEmpty()) {
                Toast.makeText(this,
                        "❌ Please enter Primary Contact",
                        Toast.LENGTH_LONG).show();
                return;
            }

            // ✅ Save Contacts
            prefs.edit()
                    .putString("primary_contact", primary)
                    .putString("secondary_contact", secondary)
                    .apply();

            // ✅ Debug Log
            Log.d("CONTACT_SAVE", "✅ Primary Saved: " + primary);
            Log.d("CONTACT_SAVE", "✅ Secondary Saved: " + secondary);

            Toast.makeText(this,
                    "✅ Contacts Saved Successfully!",
                    Toast.LENGTH_LONG).show();
        });

    }
}

package com.alertmate.safety;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class WhatsAppTriggerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String number = getIntent().getStringExtra("number");
        String message = getIntent().getStringExtra("message");

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(
                "https://wa.me/91" + number +
                        "?text=" + Uri.encode(message)
        ));

        startActivity(intent);

        finish(); // ✅ Close instantly
    }
}

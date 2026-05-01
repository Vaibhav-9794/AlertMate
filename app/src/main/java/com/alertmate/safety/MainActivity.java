package com.alertmate.safety;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_CODE = 100;
    private static final int SMS_PERMISSION_CODE = 200;
    private static final int CALL_PERMISSION_CODE = 300;
    private static final int VOICE_PERMISSION_CODE = 400;

    private static final int VOICE_REQUEST_CODE = 500;

    TextView tvStatus;
    Button btnStopSOS;

    boolean sosRunning = false;

    ShakeDetector shakeDetector;
    SoundDetector soundDetector;

    SilentAudioRecorder audioRecorder;
    File recordedFile;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        CloudinaryManager.init(this);

        // ✅ Init Cloudinary
        CloudinaryManager.init(this);

        // ✅ Init Audio Recorder
        audioRecorder = new SilentAudioRecorder();

        // ✅ Init GeoFencing Safe Zone
        GeoFenceHelper geoFenceHelper = new GeoFenceHelper(this);
        geoFenceHelper.startGeofence(26.4499, 80.3319);

        // ✅ UI IDs
        Button btnSOS = findViewById(R.id.btnSOS);
        Button btnVoiceSOS = findViewById(R.id.btnVoiceSOS);
        btnStopSOS = findViewById(R.id.btnStopSOS);

        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnContacts = findViewById(R.id.btnContacts);

        tvStatus = findViewById(R.id.tvStatus);
        btnStopSOS.setVisibility(Button.GONE);

        // ✅ Manual SOS Button
        btnSOS.setOnClickListener(v -> showSOSDialog());

        // ✅ Voice SOS Button
        btnVoiceSOS.setOnClickListener(v -> startVoiceSOS());

        // ✅ Stop SOS Button
        btnStopSOS.setOnClickListener(v -> stopSOS());

        // ✅ Emergency Contacts Screen
        btnContacts.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this,
                        EmergencyContactsActivity.class)));

        // ✅ Logout
        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs =
                    getSharedPreferences("AlertMatePrefs", MODE_PRIVATE);

            prefs.edit().putBoolean("isLoggedIn", false).apply();

            startActivity(new Intent(MainActivity.this, AuthActivity.class));
            finish();
        });

        // ✅ Shake SOS Trigger
        shakeDetector = new ShakeDetector(this, () -> {
            if (!sosRunning) {
                startSOS();
            }
        });

        // ✅ Loud Sound SOS Trigger
        soundDetector = new SoundDetector(this, () -> {
            if (!sosRunning) {
                startSOS();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // ✅ Start Listening only if SOS not running
        if (!sosRunning) {
            soundDetector.startListening();
        }
    }


    @Override
    protected void onPause() {
        super.onPause();

        // ✅ Stop Listening only if SOS not running
        if (!sosRunning) {
            soundDetector.stopListening();
        }
    }


    /* ---------------- SOS Dialog ---------------- */

    private void showSOSDialog() {
        new AlertDialog.Builder(this)
                .setTitle("🚨 Emergency SOS")
                .setMessage("Do you want to start SOS mode?")
                .setPositiveButton("YES", (dialog, which) -> startSOS())
                .setNegativeButton("Cancel", null)
                .show();
    }

    /* ---------------- START SOS ---------------- */

    private void startSOS() {

        if (!checkLocationPermission()) return;
        if (!checkSmsPermission()) return;
        if (!checkCallPermission()) return;

        if (sosRunning) {
            Toast.makeText(this,
                    "SOS Already Running!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        sosRunning = true;

        tvStatus.setText("SOS ACTIVE 🚨");
        btnStopSOS.setVisibility(Button.VISIBLE);
        SirenPlayer.startSiren(this);

        Toast.makeText(this,
                "🚨 SOS Triggered Automatically!",
                Toast.LENGTH_LONG).show();

        // ✅ Start Foreground Tracking Service
        Intent intent = new Intent(this, SOSForegroundService.class);
        ContextCompat.startForegroundService(this, intent);

        // ✅ Automatic SMS Background
        sendAutoSMS();

        // ✅ Automatic Call Background
        startAutoCall();

        // ✅ Only WhatsApp Screen Opens
        openWhatsAppOnly();

        // ✅ Auto Capture Photo Evidence
        SilentCameraCapture.capturePhoto(this, this);

        // ✅ Auto Start Audio Recording
        recordedFile = audioRecorder.startRecording(this);
    }

    /* ---------------- STOP SOS ---------------- */

    private void stopSOS() {
        SirenPlayer.stopSiren();

        if (!sosRunning) return;

        sosRunning = false;

        stopService(new Intent(this, SOSForegroundService.class));

        tvStatus.setText("Safe ✅");
        btnStopSOS.setVisibility(Button.GONE);

        // ✅ Stop Audio + Upload
        File audioFile = audioRecorder.stopRecording();

        if (audioFile != null) {
            AudioEvidenceUploader.uploadAudio(this, audioFile);
        }

        Toast.makeText(this,
                "✅ SOS Stopped Successfully",
                Toast.LENGTH_LONG).show();
    }

    /* ---------------- AUTO SMS ---------------- */

    private void sendAutoSMS() {

        SharedPreferences prefs =
                getSharedPreferences("AlertMatePrefs", MODE_PRIVATE);

        String primary = prefs.getString("primary_contact", "");

        if (primary.isEmpty()) {
            Toast.makeText(this,
                    "❌ No Emergency Contact Saved!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String message =
                "🚨 ALERTMATE SOS 🚨\n" +
                        "I am in danger!\n\n" +
                        "Live Location:\n" +
                        "https://maps.google.com/?q=26.4499,80.3319";

        SmsManager smsManager = SmsManager.getDefault();

        smsManager.sendTextMessage(
                primary,
                null,
                message,
                null,
                null
        );

        Toast.makeText(this,
                "✅ SOS SMS Sent to " + primary,
                Toast.LENGTH_LONG).show();
    }

    /* ---------------- AUTO CALL ---------------- */

    private void startAutoCall() {

        SharedPreferences prefs =
                getSharedPreferences("AlertMatePrefs", MODE_PRIVATE);

        String primary = prefs.getString("primary_contact", "");

        if (primary.isEmpty()) {
            Toast.makeText(this,
                    "❌ No Emergency Contact Saved!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + primary));
        startActivity(intent);
    }

    /* ---------------- WHATSAPP ONLY OPEN ---------------- */

    private void openWhatsAppOnly() {

        SharedPreferences prefs =
                getSharedPreferences("AlertMatePrefs", MODE_PRIVATE);

        String primary = prefs.getString("primary_contact", "");

        if (primary.isEmpty()) {
            Toast.makeText(this,
                    "❌ No Emergency Contact Saved!",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String msg =
                "🚨 SOS ALERT!\nI need help immediately!\n\nLocation:\n" +
                        "https://maps.google.com/?q=26.4499,80.3319";

        Intent intent = new Intent(Intent.ACTION_VIEW);

        intent.setData(Uri.parse(
                "https://wa.me/91" + primary +
                        "?text=" + Uri.encode(msg)
        ));

        startActivity(intent);
    }

    /* ---------------- VOICE SOS ---------------- */

    private void startVoiceSOS() {

        if (!checkVoicePermission()) return;

        Intent intent =
                new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault());

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Say 'Help Help' to activate SOS");

        startActivityForResult(intent, VOICE_REQUEST_CODE);
    }

    /* ---------------- Voice Result ---------------- */

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VOICE_REQUEST_CODE && resultCode == RESULT_OK) {

            ArrayList<String> results =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS);

            if (results != null && results.size() > 0) {

                String spokenText =
                        results.get(0).toLowerCase();

                // ✅ Strong Trigger Commands Only
                if (
                        spokenText.contains("help help") ||
                                spokenText.contains("emergency") ||
                                spokenText.contains("save me") ||
                                spokenText.contains("sos alert")
                ) {
                    startSOS();
                } else {
                    Toast.makeText(this,
                            "❌ Not Emergency Command",
                            Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    /* ---------------- Permissions ---------------- */

    private boolean checkLocationPermission() {
        return requestPermission(
                Manifest.permission.ACCESS_FINE_LOCATION,
                LOCATION_PERMISSION_CODE);
    }

    private boolean checkSmsPermission() {
        return requestPermission(
                Manifest.permission.SEND_SMS,
                SMS_PERMISSION_CODE);
    }

    private boolean checkCallPermission() {
        return requestPermission(
                Manifest.permission.CALL_PHONE,
                CALL_PERMISSION_CODE);
    }

    private boolean checkVoicePermission() {
        return requestPermission(
                Manifest.permission.RECORD_AUDIO,
                VOICE_PERMISSION_CODE);
    }

    private boolean requestPermission(String permission, int code) {

        if (ContextCompat.checkSelfPermission(this, permission)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{permission},
                    code
            );
            return false;
        }
        return true;
    }

    /* ---------------- Permission Result ---------------- */

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        Toast.makeText(this,
                (grantResults.length > 0 &&
                        grantResults[0] ==
                                PackageManager.PERMISSION_GRANTED)
                        ? "✅ Permission Granted"
                        : "❌ Permission Denied",
                Toast.LENGTH_SHORT).show();
    }
}

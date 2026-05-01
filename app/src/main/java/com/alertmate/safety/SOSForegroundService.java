package com.alertmate.safety;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

public class SOSForegroundService extends Service {

    private static final String CHANNEL_ID = "SOS_CHANNEL";

    private LiveLocationTracker tracker;

    @Override
    public void onCreate() {
        super.onCreate();

        tracker = new LiveLocationTracker(this);

        createNotificationChannel();

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setContentTitle("🚨 AlertMate SOS Active")
                        .setContentText("Tracking + SMS Running...")
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setOngoing(true);

        startForeground(1, builder.build());

        Log.d("SOS_SERVICE", "✅ Foreground Service Started");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        // ✅ FIXED: No lambda callback
        tracker.startTracking();

        return START_STICKY;
    }

    // ✅ Called from LiveLocationTracker
    public void sendSOS(Location location) {

        SharedPreferences prefs =
                getSharedPreferences("AlertMatePrefs", MODE_PRIVATE);

        String primary = prefs.getString("primary_contact", "");
        String secondary = prefs.getString("secondary_contact", "");

        Log.d("CONTACT_DEBUG", "Primary Loaded: " + primary);

        if (primary.isEmpty()) {
            Log.e("SOS_ERROR", "❌ No Primary Contact Saved!");
            return;
        }

        String link =
                "https://maps.google.com/?q=" +
                        location.getLatitude() + "," +
                        location.getLongitude();

        String msg =
                "🚨 ALERTMATE SOS!\nI need help!\n📍 Live Location:\n" + link;

        // ✅ Background SMS Auto Send
        sendSMS(primary, msg);

        if (!secondary.isEmpty()) {
            sendSMS(secondary, msg);
        }

        // ✅ WhatsApp Opens Once
        Intent whatsappIntent =
                new Intent(this, WhatsAppTriggerActivity.class);

        whatsappIntent.putExtra("number", primary);
        whatsappIntent.putExtra("message", msg);
        whatsappIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        startActivity(whatsappIntent);
    }

    private void sendSMS(String number, String message) {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            Log.e("SMS_ERROR", "❌ SMS Permission Missing!");
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();

            smsManager.sendTextMessage(
                    number,
                    null,
                    message,
                    null,
                    null
            );

            Log.d("SOS_SMS", "✅ SMS Sent to: " + number);

        } catch (Exception e) {
            Log.e("SOS_SMS", "❌ SMS Failed: " + e.getMessage());
        }
    }

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "SOS Tracking Service",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        tracker.stopTracking();

        Log.d("SOS_SERVICE", "✅ Service Stopped");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

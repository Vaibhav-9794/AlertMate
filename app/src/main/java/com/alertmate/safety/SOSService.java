package com.alertmate.safety;

import android.app.*;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class SOSService extends Service {

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        Notification notification =
                new NotificationCompat.Builder(this, "sos_channel")
                        .setContentTitle("🚨 AlertMate SOS Running")
                        .setContentText("Live tracking active...")
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .build();

        startForeground(1, notification);

        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

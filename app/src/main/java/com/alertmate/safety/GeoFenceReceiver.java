package com.alertmate.safety;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;

public class GeoFenceReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        GeofencingEvent event = GeofencingEvent.fromIntent(intent);

        if (event.hasError()) return;

        int transition = event.getGeofenceTransition();

        if (transition == Geofence.GEOFENCE_TRANSITION_EXIT) {

            Log.d("GEOFENCE", "🚨 User Left Safe Zone!");

            Toast.makeText(context,
                    "🚨 ALERT! Safe Zone Exited!",
                    Toast.LENGTH_LONG).show();

            // ✅ Auto SOS Trigger Here Later
        }
    }
}

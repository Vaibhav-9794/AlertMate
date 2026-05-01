package com.alertmate.safety;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;

import java.util.Collections;

public class GeoFenceHelper {

    private GeofencingClient geofencingClient;
    Context context;

    public GeoFenceHelper(Context context) {
        this.context = context;
        geofencingClient = LocationServices.getGeofencingClient(context);
    }

    public void startGeofence(double lat, double lng) {

        Geofence geofence = new Geofence.Builder()
                .setRequestId("AlertMateSafeZone")
                .setCircularRegion(lat, lng, 200) // 200 meters radius
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(
                        Geofence.GEOFENCE_TRANSITION_EXIT
                )
                .build();

        GeofencingRequest request = new GeofencingRequest.Builder()
                .setInitialTrigger(
                        GeofencingRequest.INITIAL_TRIGGER_EXIT
                )
                .addGeofence(geofence)
                .build();

        geofencingClient.addGeofences(
                request,
                getPendingIntent()
        );
    }

    private PendingIntent getPendingIntent() {

        Intent intent = new Intent(context, GeoFenceReceiver.class);

        return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );
    }
}

package com.alertmate.safety;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Looper;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.google.android.gms.location.*;

public class LiveLocationTracker {

    private final Context context;
    private final FusedLocationProviderClient fusedClient;
    private LocationCallback callback;

    public LiveLocationTracker(Context context) {
        this.context = context;
        fusedClient = LocationServices.getFusedLocationProviderClient(context);
    }

    public void startTracking() {

        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            Log.e("TRACKER", "❌ Location Permission Missing!");
            return;
        }

        LocationRequest request =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        10000
                ).build();

        callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {

                Location location = result.getLastLocation();

                if (location != null) {

                    Log.d("LIVE_LOCATION",
                            "📍 " + location.getLatitude()
                                    + "," + location.getLongitude());

                    // ✅ Send SOS from Service
                    if (context instanceof SOSForegroundService) {

                        ((SOSForegroundService) context)
                                .sendSOS(location);
                    }
                }
            }
        };

        fusedClient.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper()
        );
    }

    public void stopTracking() {

        if (callback != null) {
            fusedClient.removeLocationUpdates(callback);
        }
    }
}

package com.alertmate.safety;

import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import android.os.Looper;
import android.util.Log;

import com.google.android.gms.location.*;

public class
LiveLocationManager {

    private final Context context;
    private final FusedLocationProviderClient fusedClient;
    private LocationCallback callback;

    public LiveLocationManager(Context context) {
        this.context = context;
        fusedClient = LocationServices.getFusedLocationProviderClient(context);
    }

    // ✅ Start Live Location Tracking
    @SuppressLint("MissingPermission")
    public void startLocationUpdates(LocationListener listener) {

        LocationRequest request = LocationRequest.create();
        request.setInterval(5000); // every 5 sec
        request.setFastestInterval(3000);
        request.setPriority(Priority.PRIORITY_HIGH_ACCURACY);

        callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                if (result == null) return;

                Location location = result.getLastLocation();
                listener.onLocationReceived(location);
            }
        };

        fusedClient.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper()
        );

        Log.d("LIVE_LOCATION", "✅ Live Location Updates Started");
    }

    // ✅ Stop Updates
    public void stopLocationUpdates() {
        if (callback != null) {
            fusedClient.removeLocationUpdates(callback);
            Log.d("LIVE_LOCATION", "✅ Live Location Updates Stopped");
        }
    }

    // ✅ Interface Callback
    public interface LocationListener {
        void onLocationReceived(Location location);
    }
}

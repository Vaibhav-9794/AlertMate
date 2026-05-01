package com.alertmate.safety;

import android.app.Application;
import android.util.Log;

import com.cloudinary.android.MediaManager;

public class AlertMateApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        try {
            CloudinaryManager.init(this);
            Log.d("CLOUDINARY", "✅ Cloudinary Initialized Successfully");
        }
        catch (Exception e) {
            Log.e("CLOUDINARY", "❌ Already Initialized: " + e.getMessage());
        }
    }
}

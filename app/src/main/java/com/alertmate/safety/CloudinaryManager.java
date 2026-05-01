package com.alertmate.safety;

import android.content.Context;

import com.cloudinary.android.MediaManager;

import java.util.HashMap;
import java.util.Map;

public class CloudinaryManager {

    private static boolean initialized = false;

    public static void init(Context context) {

        if (initialized) return; // ✅ Prevent double init

        Map<String, Object> config = new HashMap<>();

        config.put("cloud_name", "dtpayp1og");
        config.put("api_key", "978335199893475");
        config.put("api_secret", "lQQdznr7AYIzGknyZKcbwPPiLFc");

        MediaManager.init(context, config);

        initialized = true;
    }
}


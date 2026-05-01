package com.alertmate.safety;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.cloudinary.android.MediaManager;

import java.io.File;

public class






AudioEvidenceUploader {

    public static void uploadAudio(Context context, File file) {

        if (file == null || !file.exists()) {
            Log.e("UPLOAD", "❌ Audio File Missing");
            return;
        }

        Uri uri = Uri.fromFile(file);

        MediaManager.get().upload(uri)
                .option("resource_type", "video") // Cloudinary treats audio as video
                .callback(new com.cloudinary.android.callback.UploadCallback() {

                    @Override
                    public void onStart(String requestId) {
                        Log.d("UPLOAD", "✅ Audio Upload Started...");
                    }

                    @Override
                    public void onSuccess(String requestId,
                                          java.util.Map resultData) {

                        Log.d("UPLOAD", "✅ Audio Uploaded Successfully!");
                        Log.d("UPLOAD", "URL: " + resultData.get("secure_url"));
                    }

                    @Override
                    public void onError(String requestId,
                                        com.cloudinary.android.callback.ErrorInfo error) {

                        Log.e("UPLOAD", "❌ Upload Failed: " + error.getDescription());
                    }

                    @Override
                    public void onProgress(String requestId,
                                           long bytes, long totalBytes) {}

                    @Override
                    public void onReschedule(String requestId,
                                             com.cloudinary.android.callback.ErrorInfo error) {}

                }).dispatch();
    }
}

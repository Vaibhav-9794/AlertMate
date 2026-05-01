package com.alertmate.safety;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;

import java.util.Map;

public class EvidenceUploader {

    // ✅ Upload Photo Evidence
    public static void uploadImage(Context context, Uri imageUri) {

        MediaManager.get().upload(imageUri)

                // ✅ Upload Preset Name (Cloudinary Dashboard wala)
                .unsigned("alertmate_unsigned")

                // ✅ Cloudinary folder
                .option("folder", "alertmate_evidence/images")

                .callback(new UploadCallback() {

                    @Override
                    public void onStart(String requestId) {
                        Log.d("UPLOAD", "✅ Image Upload Started...");
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {

                        Log.d("UPLOAD", "✅ Image Uploaded Successfully!");

                        Log.d("UPLOAD", "✅ URL: " +
                                resultData.get("secure_url"));
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Log.e("UPLOAD", "❌ Upload Failed: " +
                                error.getDescription());
                    }

                    @Override public void onProgress(String requestId, long bytes, long totalBytes) {}
                    @Override public void onReschedule(String requestId, ErrorInfo error) {}
                })

                .dispatch();
    }



    // ✅ Upload Audio Evidence
    public static void uploadAudio(Context context, Uri audioUri) {

        MediaManager.get().upload(audioUri)

                // ✅ Unsigned Preset Required
                .unsigned("alertmate_unsigned")

                // ✅ Audio treated as Video in Cloudinary
                .option("resource_type", "video")

                .option("folder", "alertmate_evidence/audios")

                .callback(new UploadCallback() {

                    @Override
                    public void onStart(String requestId) {
                        Log.d("UPLOAD", "✅ Audio Upload Started...");
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {

                        Log.d("UPLOAD", "✅ Audio Uploaded Successfully!");
                        Log.d("UPLOAD", "✅ URL: " + resultData.get("secure_url"));
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {

                        Log.e("UPLOAD", "❌ Audio Upload Failed: " + error.getDescription());
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                })
                .dispatch();
    }
}

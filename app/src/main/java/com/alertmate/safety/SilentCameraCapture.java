package com.alertmate.safety;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;

public class SilentCameraCapture {

    public static void capturePhoto(Context context, LifecycleOwner owner) {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(context);

        cameraProviderFuture.addListener(() -> {

            try {

                ProcessCameraProvider cameraProvider =
                        cameraProviderFuture.get();

                ImageCapture imageCapture =
                        new ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build();

                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;

                // ✅ Unbind old camera
                cameraProvider.unbindAll();

                // ✅ Bind camera lifecycle
                cameraProvider.bindToLifecycle(
                        owner,
                        cameraSelector,
                        imageCapture
                );

                // ✅ Save file locally
                File photoFile = new File(
                        context.getExternalFilesDir(null),
                        "SOS_" + System.currentTimeMillis() + ".jpg"
                );

                ImageCapture.OutputFileOptions options =
                        new ImageCapture.OutputFileOptions.Builder(photoFile).build();

                imageCapture.takePicture(
                        options,
                        ContextCompat.getMainExecutor(context),

                        new ImageCapture.OnImageSavedCallback() {

                            @Override
                            public void onImageSaved(ImageCapture.OutputFileResults output) {

                                Uri uri = Uri.fromFile(photoFile);

                                Log.d("CAMERA", "✅ Photo Captured: " + uri);

                                // ✅ Upload Image to Cloudinary
                                EvidenceUploader.uploadImage(context, uri);
                            }

                            @Override
                            public void onError(ImageCaptureException e) {

                                Log.e("CAMERA", "❌ Capture Failed: " + e.getMessage());
                            }
                        }
                );

            } catch (Exception e) {

                Log.e("CAMERA", "❌ Camera Error: " + e.getMessage());
            }

        }, ContextCompat.getMainExecutor(context));
    }
}

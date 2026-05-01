package com.alertmate.safety;

import android.content.Context;
import android.media.MediaRecorder;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.IOException;

public class SilentAudioRecorder {

    private MediaRecorder recorder;
    private File audioFile;
    private Context appContext; // ✅ Save context here

    /* ✅ START RECORDING */

    public File startRecording(Context context) {

        try {

            // ✅ Store Context for later Upload Use
            this.appContext = context;

            // ✅ Evidence Folder Path
            File evidenceFolder = new File(
                    context.getExternalFilesDir(null),
                    "AlertMateEvidence"
            );

            if (!evidenceFolder.exists()) {
                evidenceFolder.mkdirs();
            }

            // ✅ Audio File Name
            audioFile = new File(
                    evidenceFolder,
                    "audio_" + System.currentTimeMillis() + ".3gp"
            );

            recorder = new MediaRecorder();

            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            recorder.setOutputFile(audioFile.getAbsolutePath());

            recorder.prepare();
            recorder.start();

            Log.d("AUDIO", "✅ Recording Started: " + audioFile.getAbsolutePath());

            return audioFile;

        } catch (IOException e) {
            e.printStackTrace();
            Log.e("AUDIO", "❌ Recording Failed: " + e.getMessage());
        }

        return null;
    }

    /* ✅ STOP RECORDING */

    public File stopRecording() {

        try {
            if (recorder != null) {

                recorder.stop();
                recorder.release();
                recorder = null;

                Log.d("AUDIO", "✅ Recording Stopped");

                return audioFile;
            }

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("AUDIO", "❌ Stop Failed: " + e.getMessage());
        }

        return null;
    }

    /* ✅ UPLOAD AUDIO TO CLOUDINARY */

    public void uploadAudioToCloud(File file) {

        if (file == null || !file.exists()) {
            Log.e("AUDIO", "❌ Audio file not found for upload");
            return;
        }

        Uri uri = Uri.fromFile(file);

        // ✅ FIXED Upload Call (Context + Uri)
        EvidenceUploader.uploadAudio(appContext, uri);

        Log.d("AUDIO", "✅ Upload Started: " + file.getName());
    }
}

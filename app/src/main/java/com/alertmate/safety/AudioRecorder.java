package com.alertmate.safety;

import android.content.Context;
import android.media.MediaRecorder;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.IOException;

public class AudioRecorder {

    private MediaRecorder recorder;
    private File audioFile;
    private Context context;

    public AudioRecorder(Context context) {
        this.context = context;
    }

    // ✅ Start Recording
    public void startRecording() {
        try {
            // Save audio file in internal storage
            audioFile = new File(
                    context.getExternalFilesDir(null),
                    "audio_evidence_" + System.currentTimeMillis() + ".mp3"
            );

            recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setOutputFile(audioFile.getAbsolutePath());

            recorder.prepare();
            recorder.start();

            Log.d("AUDIO", "✅ Recording Started: " + audioFile.getAbsolutePath());

        } catch (IOException e) {
            Log.e("AUDIO", "❌ Recording Failed: " + e.getMessage());
        }
    }

    // ✅ Stop Recording and Return File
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
            Log.e("AUDIO", "❌ Stop Failed: " + e.getMessage());
        }

        return null;
    }

    // ✅ Upload Audio to Cloudinary
    public void uploadAudioToCloud(File file) {

        if (file == null) return;

        Uri audioUri = Uri.fromFile(file);

        EvidenceUploader.uploadAudio(context, audioUri);

        Log.d("AUDIO", "✅ Upload Started...");
    }
}

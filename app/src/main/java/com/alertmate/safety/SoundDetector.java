package com.alertmate.safety;

import android.content.Context;
import android.media.MediaRecorder;
import android.os.Handler;

import java.io.File;

public class SoundDetector {

    private MediaRecorder recorder;
    private Handler handler = new Handler();
    private boolean listening = false;

    private OnSoundListener listener;
    private Context context;

    private static final int SOUND_THRESHOLD = 20000;

    public interface OnSoundListener {
        void onLoudSound();
    }

    public SoundDetector(Context context, OnSoundListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void startListening() {

        if (listening) return;

        try {

            recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

            File file = new File(context.getCacheDir(), "sound.3gp");
            recorder.setOutputFile(file.getAbsolutePath());

            recorder.prepare();
            recorder.start();

            listening = true;

            monitor();

        } catch (Exception e) {
            e.printStackTrace();
            listening = false;
        }
    }

    private void monitor() {

        handler.postDelayed(() -> {

            if (!listening || recorder == null) return;

            try {

                int amp = recorder.getMaxAmplitude();

                if (amp > SOUND_THRESHOLD) {
                    listener.onLoudSound();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            monitor();

        }, 1000);
    }

    public void stopListening() {

        listening = false;

        try {
            if (recorder != null) {
                recorder.stop();
                recorder.release();
                recorder = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

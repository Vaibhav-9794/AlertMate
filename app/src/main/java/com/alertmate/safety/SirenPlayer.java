package com.alertmate.safety;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;

public class SirenPlayer {

    private static MediaPlayer mediaPlayer;

    // ✅ Start Siren
    public static void startSiren(Context context) {

        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(context, R.raw.sos_siren);
                mediaPlayer.setLooping(true); // ✅ Siren keeps playing
            }

            mediaPlayer.start();
            Log.d("SIREN", "✅ Siren Started!");

        } catch (Exception e) {
            Log.e("SIREN", "❌ Siren Error: " + e.getMessage());
        }
    }

    // ✅ Stop Siren
    public static void stopSiren() {

        try {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
            }

            Log.d("SIREN", "✅ Siren Stopped!");

        } catch (Exception e) {
            Log.e("SIREN", "❌ Stop Error: " + e.getMessage());
        }
    }
}

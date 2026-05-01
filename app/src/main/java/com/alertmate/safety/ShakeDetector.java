package com.alertmate.safety;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class ShakeDetector {

    private SensorManager sensorManager;
    private Sensor sensor;
    private OnShakeListener listener;

    public interface OnShakeListener {
        void onShake();
    }

    public ShakeDetector(Context context, OnShakeListener listener) {
        this.listener = listener;

        sensorManager =
                (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    public void start() {
        sensorManager.registerListener(shakeListener,
                sensor,
                SensorManager.SENSOR_DELAY_UI);
    }

    public void stop() {
        sensorManager.unregisterListener(shakeListener);
    }

    private final SensorEventListener shakeListener =
            new SensorEventListener() {

                @Override
                public void onSensorChanged(SensorEvent event) {

                    float x = event.values[0];
                    float y = event.values[1];
                    float z = event.values[2];

                    float acceleration =
                            (float) Math.sqrt(x * x + y * y + z * z);

                    if (acceleration > 20) {
                        listener.onShake();
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
}

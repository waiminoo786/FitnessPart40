package com.brightcove.player.video360;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.WindowManager;
import com.google.android.exoplayer2.extractor.p007ts.TsExtractor;
import java.util.Arrays;

/* loaded from: classes2.dex */
public class RotationMonitor {
    private static final String TAG = "RotationMonitor";
    private float[] accelerationVector;
    private float[] gravityVector;
    private float lastAzimuth;
    private float lastPitch;
    private float lastRoll;
    private Listener listener;
    private float[] magneticVector;
    private boolean receiving;
    private final SensorManager sensorManager;
    private final WindowManager windowManager;
    private final SensorEventListener sensorEventListener = new SensorEventListener() { // from class: com.brightcove.player.video360.RotationMonitor.1
        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int i) {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent sensorEvent) {
            if (sensorEvent.sensor.getType() == 11) {
                float[] fArr = new float[16];
                SensorManager.getRotationMatrixFromVector(fArr, sensorEvent.values);
                RotationMonitor.this.onRotation(fArr);
                return;
            }
            int type = sensorEvent.sensor.getType();
            if (type == 1) {
                RotationMonitor.this.accelerationVector = Arrays.copyOf(sensorEvent.values, sensorEvent.values.length);
            } else if (type == 2) {
                RotationMonitor.this.magneticVector = Arrays.copyOf(sensorEvent.values, sensorEvent.values.length);
            } else if (type != 9) {
                return;
            } else {
                RotationMonitor.this.gravityVector = Arrays.copyOf(sensorEvent.values, sensorEvent.values.length);
            }
            float[] fArr2 = RotationMonitor.this.gravityVector != null ? RotationMonitor.this.gravityVector : RotationMonitor.this.accelerationVector;
            if (fArr2 == null || RotationMonitor.this.magneticVector == null) {
                return;
            }
            float[] fArr3 = new float[16];
            SensorManager.getRotationMatrix(fArr3, null, fArr2, RotationMonitor.this.magneticVector);
            RotationMonitor.this.onRotation(fArr3);
        }
    };
    private int lastOrientation = getRotation();

    public interface Listener {
        void onChanged(int i, float f, float f2, float f3, float f4, float f5, float f6);

        void onDetected(int i, float f, float f2, float f3);
    }

    public synchronized Listener getListener() {
        return this.listener;
    }

    public synchronized void setListener(Listener listener) {
        this.listener = listener;
    }

    public RotationMonitor(Context context) {
        this.sensorManager = (SensorManager) context.getSystemService("sensor");
        this.windowManager = (WindowManager) context.getSystemService("window");
    }

    private Sensor activateSensor(int i) {
        Sensor defaultSensor = this.sensorManager.getDefaultSensor(i);
        if (defaultSensor != null) {
            this.sensorManager.registerListener(this.sensorEventListener, defaultSensor, 50000);
        }
        return defaultSensor;
    }

    public void startTracking() {
        if (activateSensor(11) == null) {
            activateSensor(1);
            activateSensor(4);
            activateSensor(2);
        }
    }

    public void stopTracking() {
        this.sensorManager.unregisterListener(this.sensorEventListener);
        this.receiving = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onRotation(float[] fArr) {
        float f;
        float f2;
        float f3;
        float f4;
        float[] orientation = SensorManager.getOrientation(getOrientedRotationMatrix(fArr), new float[3]);
        float degrees = (float) Math.toDegrees(orientation[0]);
        float degrees2 = (float) Math.toDegrees(orientation[1]);
        float degrees3 = (float) Math.toDegrees(orientation[2]);
        int rotation = getRotation();
        if (this.receiving && rotation == this.lastOrientation) {
            float f5 = degrees - this.lastAzimuth;
            float f6 = degrees2 - this.lastPitch;
            if (Math.signum(degrees3) == Math.signum(this.lastRoll)) {
                f4 = degrees3 - this.lastRoll;
            } else {
                f4 = this.lastRoll + degrees3;
            }
            f = f5;
            f2 = f6;
            f3 = f4;
        } else {
            this.lastAzimuth = degrees;
            this.lastPitch = degrees2;
            this.lastRoll = degrees3;
            this.receiving = true;
            this.lastOrientation = rotation;
            Listener listener = getListener();
            if (listener != null) {
                listener.onDetected(rotation, degrees, degrees2, degrees3);
            }
            f = 0.0f;
            f2 = 0.0f;
            f3 = 0.0f;
        }
        if (Math.sqrt((f2 * f2) + (f3 * f3) + (f * f)) > 1.0d) {
            this.lastAzimuth = degrees;
            this.lastPitch = degrees2;
            this.lastRoll = degrees3;
            Listener listener2 = getListener();
            if (listener2 != null) {
                listener2.onChanged(rotation, degrees, degrees2, degrees3, f, f2, f3);
            }
        }
    }

    public int getRotation() {
        return this.windowManager.getDefaultDisplay().getRotation();
    }

    private float[] getOrientedRotationMatrix(float[] fArr) {
        int rotation = getRotation();
        int i = TsExtractor.TS_STREAM_TYPE_HDMV_DTS;
        int i2 = TsExtractor.TS_STREAM_TYPE_AC3;
        if (rotation == 1) {
            i2 = 130;
            i = 129;
        } else if (rotation != 2) {
            if (rotation != 3) {
                i2 = 1;
                i = 2;
            } else {
                i = 1;
                i2 = 2;
            }
        }
        float[] fArr2 = new float[fArr.length];
        SensorManager.remapCoordinateSystem(fArr, i, i2, fArr2);
        return fArr2;
    }
}

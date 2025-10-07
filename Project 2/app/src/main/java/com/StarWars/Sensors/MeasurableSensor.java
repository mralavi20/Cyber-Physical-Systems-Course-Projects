///  SOURCE: https://github.com/philipplackner/SensorGuide
package com.StarWars.Sensors;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Trace;

import java.util.HashMap;
import java.util.Map;


public class MeasurableSensor implements SensorEventListener {

        protected final int sensorType;
        protected final Context context;
        private final String sensorFeature;

        protected OnSensorValuesChangedListener onSensorValuesChanged;

        private SensorManager sensorManager;
        private Sensor sensor;
        public MeasurableSensor(){
            sensorType = 0;
            context = null;
            sensorFeature = null;
        }

        public MeasurableSensor(Context context, String sensorFeature, int sensorType) {
            this.context = context;
            this.sensorFeature = sensorFeature;
            this.sensorType = sensorType;
        }

        public interface OnSensorValuesChangedListener {
            void onValuesChanged(Map<String, Float> values);
        }

        public void setOnSensorValuesChangedListener(OnSensorValuesChangedListener listener) {
            this.onSensorValuesChanged = listener;
        }

        public boolean doesSensorExist() {
            PackageManager pm = context.getPackageManager();
            return pm.hasSystemFeature(sensorFeature);
        }

        /**
         * Start listening to sensor updates
         */
        public void startListening() {
            if (!doesSensorExist()) {
                return;
            }

            if (sensorManager == null && sensor == null) { // its the first time we are calling this.
                sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
                Trace.beginSection("traceSensorChange");
                sensor = sensorManager.getDefaultSensor(sensorType);
            }

            if (sensor != null) {
                sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME);
            }
        }

        /**
         * Stop listening to sensor updates
         */
        public void stopListening() {
            if (!doesSensorExist() || sensorManager == null) {
                return;
            }

            sensorManager.unregisterListener(this);
        }

        @Override
        public void onSensorChanged(SensorEvent event) {
            if (!doesSensorExist()) {
                return;
            }

            if (event.sensor.getType() == sensorType && onSensorValuesChanged != null) {
                Trace.endSection();
                Map<String, Float> valueMap = new HashMap<>();
                valueMap.put("z", event.values[0]);
                valueMap.put("x", event.values[1]);
                valueMap.put("y", event.values[2]);
                valueMap.put("timestamp", (float) (event.timestamp));
                onSensorValuesChanged.onValuesChanged(valueMap);
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
            // Optional: implement if needed
        }
    }

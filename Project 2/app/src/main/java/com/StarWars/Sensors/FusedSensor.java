package com.StarWars.Sensors;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.os.Trace;


import androidx.annotation.NonNull;

import com.StarWars.utils.Filter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FusedSensor extends MeasurableSensor {


    private final SensorCalibrator gyroXCalibrator = new SensorCalibrator();
    private final SensorCalibrator gyroYCalibrator = new SensorCalibrator();
    private final SensorCalibrator gyroZCalibrator = new SensorCalibrator();
    private final SensorCalibrator accelXCalibrator = new SensorCalibrator();
    private final SensorCalibrator accelYCalibrator = new SensorCalibrator();
    private final float NS2S = 1.0f / 1000000000.0f;
    private final int SAMPLE_COUNTS = 200;

    private final float alpha = 0.8f;
    private final double complementaryAlpha = 0.98;

    float[] gyroOrientation = new float[3];

    private final MeasurableSensor accelerometerSensor;
    private final MeasurableSensor gyroscopeSensor;
    private final MeasurableSensor magnetometerSensor;

    private double magYaw = 0;

    public boolean CalibrateMode = true;


    private float gyroTimeStamp = 0;

    private float[] accelData = new float[3];
    float[] gyroMatrix = new float[9];


    private Map<String, Float> accelValues;
    private Map<String, Float> gyroValues;

    private Map<String, Float> magnetoValues;

    private boolean hasAccel = false, hasGyro = false, hasMagnetometer = false;

    private static final int MOVING_AVG_WINDOW = 30;
    private final List<Double> zRotationHistory = new ArrayList<>();

    public void initSensors(){
        accelerometerSensor.setOnSensorValuesChangedListener(values -> {
            accelValues = new HashMap<String, Float>(values);
            hasAccel = true;
            tryEmitFusedValues();
        });

        gyroscopeSensor.setOnSensorValuesChangedListener(values -> {
            gyroValues = new HashMap<String, Float>(values);
            hasGyro = true;
            tryEmitFusedValues();
        });

        magnetometerSensor.setOnSensorValuesChangedListener(values -> {
            magnetoValues = new HashMap<String, Float>(values);
            hasMagnetometer = true;
            tryEmitFusedValues();
        });
    }

    public void initGyroMatrix(){
        gyroMatrix[0] = 1.0f; gyroMatrix[1] = 0.0f; gyroMatrix[2] = 0.0f;
        gyroMatrix[3] = 0.0f; gyroMatrix[4] = 1.0f; gyroMatrix[5] = 0.0f;
        gyroMatrix[6] = 0.0f; gyroMatrix[7] = 0.0f; gyroMatrix[8] = 1.0f;
    }

    public FusedSensor(Context context) {
        initGyroMatrix();
        accelerometerSensor = new MeasurableSensor(context, PackageManager.FEATURE_SENSOR_ACCELEROMETER, Sensor.TYPE_ACCELEROMETER_UNCALIBRATED);
        gyroscopeSensor     = new MeasurableSensor(context, PackageManager.FEATURE_SENSOR_GYROSCOPE, Sensor.TYPE_GYROSCOPE_UNCALIBRATED);
        magnetometerSensor  = new MeasurableSensor(context, PackageManager.FEATURE_SENSOR_COMPASS, Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED);
        initSensors();
    }

    public void resetSensors(){
        initGyroMatrix();
        initSensors();
        hasAccel = false;
        hasGyro = false;
        hasMagnetometer = false;
        CalibrateMode = true;
        tryEmitFusedValues();
    }

    @Override
    public boolean doesSensorExist() {
        return accelerometerSensor.doesSensorExist()
                && gyroscopeSensor.doesSensorExist()
                && magnetometerSensor.doesSensorExist();
    }

    @Override
    public void startListening() {
        accelerometerSensor.startListening();
        gyroscopeSensor.startListening();
        magnetometerSensor.startListening();
    }

    @Override
    public void stopListening() {
        accelerometerSensor.stopListening();
        gyroscopeSensor.stopListening();
        magnetometerSensor.stopListening();
    }

    private void tryEmitFusedValues() {
        Trace.beginSection("traceEmitFusedValues");
        if (CalibrateMode && accelYCalibrator.getSampleSize() > SAMPLE_COUNTS)
            calibrateGyroMagneto();

        if (hasGyro)
            processGyroSensorReceivedData();

        if (hasAccel)
            processAccelSensorReceivedData();

        if (hasMagnetometer)
            processMagnetoSensorReceivedData();

        if (hasAccel && hasGyro && hasMagnetometer && onSensorValuesChanged != null)
            processAllSensorsAndEmitResult();

        Trace.endSection();
    }

    private void processAllSensorsAndEmitResult() {
        double zRotation = gyroOrientation[0];
        double fusedZRotation = zRotation * complementaryAlpha + (1-complementaryAlpha) * magYaw;
        double averagedZRotation = 0;
        if (!CalibrateMode) {
            Trace.beginSection("traceFilter");
            zRotationHistory.add(fusedZRotation);
            averagedZRotation = Filter.circularMovingAverage(zRotationHistory, MOVING_AVG_WINDOW);
            Trace.endSection();

        }
        HashMap<String, Float> fusedValues = new HashMap<>();
        fusedValues.put("z_rotation", (float) Math.toDegrees(averagedZRotation));
        fusedValues.put("x_rotation",gyroOrientation[1]);
        fusedValues.put("y_rotation",gyroOrientation[2]);

        float filteredAx = 0, filteredAy = 0;

        filteredAx = alpha * filteredAx + (1 - alpha) * accelData[1];
        filteredAy = alpha * filteredAy + (1 - alpha) * accelData[2];

        fusedValues.put("z_angle",accelData[0]);

        fusedValues.put("x_angle", filteredAx - accelXCalibrator.getBias());
        fusedValues.put("y_angle", filteredAy - accelYCalibrator.getBias());

        if (CalibrateMode)
            addSamplesForCalibration(filteredAx, filteredAy);
        else
            onSensorValuesChanged.onValuesChanged(fusedValues);

    }

    private void addSamplesForCalibration(float filteredAx, float filteredAy) {
        gyroZCalibrator.addSample(gyroValues.get("z"));
        gyroXCalibrator.addSample(gyroValues.get("x"));
        gyroYCalibrator.addSample(gyroValues.get("y"));
        accelXCalibrator.addSample(filteredAx);
        accelYCalibrator.addSample(filteredAy);
    }

    private void calibrateGyroMagneto() {
        CalibrateMode = false;
        gyroXCalibrator.computeBias();
        gyroYCalibrator.computeBias();
        gyroZCalibrator.computeBias();
        accelXCalibrator.computeBias();
        accelYCalibrator.computeBias();
    }

    private void processMagnetoSensorReceivedData() {
        float ax = accelValues.get("x");
        float ay = accelValues.get("y");
        float az = accelValues.get("z");

        float mx = magnetoValues.get("x");
        float my = magnetoValues.get("y");
        float mz = magnetoValues.get("z");

        float normA = (float) Math.sqrt(ax * ax + ay * ay + az * az);
        ax /= normA;
        ay /= normA;
        az /= normA;

        float pitch = (float) Math.asin(-ax);
        float roll = (float) Math.atan2(ay, az);

        float xh = (float) (mx * Math.cos(pitch) + mz * Math.sin(pitch));
        float yh = (float) (mx * Math.sin(roll) * Math.sin(pitch) +
                my * Math.cos(roll) -
                mz * Math.sin(roll) * Math.cos(pitch));

        magYaw  =  Math.atan2(-yh, xh);
    }

    private void processAccelSensorReceivedData() {
        float x  = (float)Math.toDegrees( Math.atan2( accelValues.get("x"), accelValues.get("y") ) );

        float y = (float)Math.toDegrees( Math.atan2( -accelValues.get("z"),
                (float)Math.sqrt( accelValues.get("x")*accelValues.get("x") + accelValues.get("y")*accelValues.get("y") ) ) );

        float z = (float)Math.toDegrees( Math.atan2( accelValues.get("z"),
                (float)Math.sqrt( accelValues.get("z")*accelValues.get("z") + accelValues.get("x")*accelValues.get("x") ) ) );

        accelData[0] =z;
        accelData[1] =x;
        accelData[2] =y;
    }

    private void processGyroSensorReceivedData() {
        if (gyroTimeStamp != 0) {
            float[] deltaMatrix = new float[9];
            float[] deltaVector = new float[4];

            float dT = (gyroValues.get("timestamp") - gyroTimeStamp) * NS2S;
            float[] gyroData = subtractBiasFromGyro();

            SensorMathUtils.getRotationVectorFromGyro(gyroData, deltaVector, dT / 2.0f);
            SensorMathUtils.getRotationMatrixFromVector(deltaMatrix, deltaVector);
            SensorMathUtils.multiplyMatrix(gyroMatrix, deltaMatrix, gyroMatrix);
            gyroOrientation[0] = (float) Math.atan2(gyroMatrix[1], gyroMatrix[4]);
            gyroOrientation[1] = (float) Math.asin(-gyroMatrix[7]);
            gyroOrientation[2] = (float) Math.atan2(-gyroMatrix[6], gyroMatrix[8]);
        }
        gyroTimeStamp = gyroValues.get("timestamp");
    }

    private float[] subtractBiasFromGyro() {
        float[] gyroData = new float[3];
        gyroData[0] = gyroValues.get("z") - gyroZCalibrator.getBias();
        gyroData[1] = gyroValues.get("x") - gyroXCalibrator.getBias();
        gyroData[2] = gyroValues.get("y") - gyroYCalibrator.getBias();
        return gyroData;
    }
}
package com.StarWars.Sensors;

public class SensorMathUtils {

    // Existing methods...

    public static void multiplyMatrix(float[] a, float[] b, float[] result) {
        float[] temp = new float[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                temp[i * 3 + j] = 0;
                for (int k = 0; k < 3; k++) {
                    temp[i * 3 + j] += a[i * 3 + k] * b[k * 3 + j];
                }
            }
        }
        System.arraycopy(temp, 0, result, 0, 9);
    }

    public static void getRotationVectorFromGyro(float[] gyroValues, float[] deltaRotationVector, float timeFactor) {
        float omegaMagnitude = (float) Math.sqrt(
                gyroValues[0] * gyroValues[0] +
                        gyroValues[1] * gyroValues[1] +
                        gyroValues[2] * gyroValues[2]);

        if (omegaMagnitude > 1e-5) {
            gyroValues[0] /= omegaMagnitude;
            gyroValues[1] /= omegaMagnitude;
            gyroValues[2] /= omegaMagnitude;
        }

        float sinThetaOverTwo = (float) Math.sin(timeFactor * omegaMagnitude);
        float cosThetaOverTwo = (float) Math.cos(timeFactor * omegaMagnitude);

        deltaRotationVector[0] = sinThetaOverTwo * gyroValues[0];
        deltaRotationVector[1] = sinThetaOverTwo * gyroValues[1];
        deltaRotationVector[2] = sinThetaOverTwo * gyroValues[2];
        deltaRotationVector[3] = cosThetaOverTwo;
    }

    // This is the custom implementation replacing SensorManager.getRotationMatrixFromVector
    public static void getRotationMatrixFromVector(float[] R, float[] rotationVector) {
        float q0;
        float q1 = rotationVector[0];
        float q2 = rotationVector[1];
        float q3 = rotationVector[2];

        if (rotationVector.length >= 4) {
            q0 = rotationVector[3];
        } else {
            q0 = 1 - q1 * q1 - q2 * q2 - q3 * q3;
            q0 = (q0 > 0) ? (float) Math.sqrt(q0) : 0;
        }

        float sq_q1 = 2 * q1 * q1;
        float sq_q2 = 2 * q2 * q2;
        float sq_q3 = 2 * q3 * q3;
        float q1_q2 = 2 * q1 * q2;
        float q3_q0 = 2 * q3 * q0;
        float q1_q3 = 2 * q1 * q3;
        float q2_q0 = 2 * q2 * q0;
        float q2_q3 = 2 * q2 * q3;
        float q1_q0 = 2 * q1 * q0;

        if (R.length == 9) {
            R[0] = 1 - sq_q2 - sq_q3;
            R[1] = q1_q2 - q3_q0;
            R[2] = q1_q3 + q2_q0;

            R[3] = q1_q2 + q3_q0;
            R[4] = 1 - sq_q1 - sq_q3;
            R[5] = q2_q3 - q1_q0;

            R[6] = q1_q3 - q2_q0;
            R[7] = q2_q3 + q1_q0;
            R[8] = 1 - sq_q1 - sq_q2;
        }
    }
}

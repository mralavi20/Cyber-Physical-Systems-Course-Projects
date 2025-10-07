package com.StarWars.Sensors;

import java.util.ArrayList;
import java.util.List;

public class SensorCalibrator {
    private final List<Float> samples = new ArrayList<>();
    private float bias = 0;

    public void addSample(float value) {
        samples.add(value);
    }

    public void computeBias() {
        if (samples.isEmpty()) return;
        float sum = samples.stream().reduce(0f, Float::sum);
        bias = sum / samples.size();
        samples.clear();
    }

    public void reset(){
        bias = 0;
        samples.clear();
    }

    public float getBias() {
        return bias;
    }
    public float getSampleSize(){
        return samples.size();
    }
}
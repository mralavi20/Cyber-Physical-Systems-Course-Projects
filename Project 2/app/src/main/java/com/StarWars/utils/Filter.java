package com.StarWars.utils;

import java.util.List;

public class Filter {
    public static double circularMovingAverage(List<Double> angles, int windowSize) {
        int size = angles.size();
        if (size == 0) return 0;

        int start = Math.max(0, size - windowSize);
        double sumSin = 0;
        double sumCos = 0;

        for (int i = start; i < size; i++) {
            sumSin += Math.sin(angles.get(i));
            sumCos += Math.cos(angles.get(i));
        }
        return Math.atan2(sumSin, sumCos);
    }
}

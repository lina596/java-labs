package edu.course.lab04;

import java.util.Objects;

public final class DataSample {
    private final double[] features;

    public DataSample(double[] features) {
        Objects.requireNonNull(features, "Вектор не должен быть null");
        this.features = features.clone();
    }

    public double[] getFeatures() {
        return features.clone();
    }
}

package edu.course.lab04;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {
    @Test
    void changingInputArrayDoesNotChangeSample() {
        double[] input = {1.0, 2.0};
        DataSample sample = new DataSample(input);

        input[0] = 100.0;

        assertArrayEquals(new double[] {1.0, 2.0}, sample.getFeatures());
    }

    @Test
    void changingReturnedArrayDoesNotChangeSample() {
        DataSample sample = new DataSample(new double[] {1.0, 2.0});
        double[] output = sample.getFeatures();

        output[0] = 100.0;

        assertArrayEquals(new double[] {1.0, 2.0}, sample.getFeatures());
    }
}

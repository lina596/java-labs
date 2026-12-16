package edu.course.lab08;

public final class PartStatistics {
    private final double sum;
    private final double mean;

    public PartStatistics(double sum, double mean) {
        this.sum = sum;
        this.mean = mean;
    }

    public double getSum() { return sum; }
    public double getMean() { return mean; }
}

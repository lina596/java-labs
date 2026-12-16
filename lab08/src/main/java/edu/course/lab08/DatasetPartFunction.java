package edu.course.lab08;

/** Независимая прикладная задача, без собственного executor и общего состояния. */
public final class DatasetPartFunction implements TaskFunction<double[], PartStatistics> {
    @Override
    public PartStatistics apply(double[] values) throws InterruptedException {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Часть набора должна содержать числа");
        }
        double sum = 0;
        for (double value : values) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException("Расчёт прерван");
            }
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("NaN и бесконечность запрещены");
            }
            sum += value;
            if (!Double.isFinite(sum)) {
                throw new IllegalArgumentException("Переполнение суммы");
            }
        }
        return new PartStatistics(sum, sum / values.length);
    }
}

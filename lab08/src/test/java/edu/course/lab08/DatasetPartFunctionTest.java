package edu.course.lab08;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class DatasetPartFunctionTest {
    private final DatasetPartFunction function = new DatasetPartFunction();

    @Test
    void calculatesSumAndMeanWithoutChangingArray() throws Exception {
        double[] input = {1, -2, 4};
        double[] before = input.clone();
        PartStatistics result = function.apply(input);
        assertEquals(3.0, result.getSum(), 1e-9);
        assertEquals(1.0, result.getMean(), 1e-9);
        assertArrayEquals(before, input);
    }

    @Test
    void singletonAndZeroAreValid() throws Exception {
        PartStatistics result = function.apply(new double[] {0});
        assertEquals(0.0, result.getSum(), 1e-9);
        assertEquals(0.0, result.getMean(), 1e-9);
    }

    @Test
    void rejectsInvalidParts() {
        assertThrows(IllegalArgumentException.class, () -> function.apply(null));
        assertThrows(IllegalArgumentException.class, () -> function.apply(new double[0]));
        assertThrows(IllegalArgumentException.class, () -> function.apply(new double[] {Double.NaN}));
        assertThrows(IllegalArgumentException.class, () -> function.apply(new double[] {Double.POSITIVE_INFINITY}));
        assertThrows(IllegalArgumentException.class, () -> function.apply(new double[] {Double.MAX_VALUE, Double.MAX_VALUE}));
    }

    @Test
    void processesIndependentDatasetPartsAndKeepsPartialSuccesses() throws Exception {
        BatchProcessor<double[], PartStatistics> processor = new BatchProcessor<>();
        List<double[]> input = Arrays.asList(new double[] {10, 20}, new double[0], new double[] {-3, 3});
        double[] firstBefore = input.get(0).clone();
        double[] lastBefore = input.get(2).clone();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<PartStatistics>> sequential = processor.processSequentially(input, function);
            List<TaskResult<PartStatistics>> concurrent = processor.processConcurrently(input, function, executor);
            for (List<TaskResult<PartStatistics>> results : List.of(sequential, concurrent)) {
                assertEquals(3, results.size());
                assertEquals(30.0, results.get(0).value().getSum(), 1e-9);
                assertEquals(15.0, results.get(0).value().getMean(), 1e-9);
                assertFalse(results.get(1).isSuccess());
                assertEquals(1, results.get(1).index());
                assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
                assertEquals(0.0, results.get(2).value().getMean(), 1e-9);
            }
            assertArrayEquals(firstBefore, input.get(0));
            assertArrayEquals(lastBefore, input.get(2));
            assertEquals(3, input.size());
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }
        assertTrue(executor.isTerminated());
    }
}

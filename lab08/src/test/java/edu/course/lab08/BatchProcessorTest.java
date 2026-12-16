package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class BatchProcessorTest {
    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    private void close(ExecutorService executor) throws InterruptedException {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void emptyInputDoesNotCallFunction() throws Exception {
        TaskFunction<Integer, Integer> function = value -> {
            fail("Не должно быть вызовов");
            return value;
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processSequentially(List.of(), function).isEmpty());
            assertTrue(processor.processConcurrently(List.of(), function, executor).isEmpty());
            assertFalse(executor.isShutdown());
        } finally {
            close(executor);
        }
    }

    @Test
    void sequentiallyPreservesSuccessesPositionsAndOriginalError() {
        IllegalArgumentException failure = new IllegalArgumentException("bad part");
        List<TaskResult<Integer>> results = processor.processSequentially(List.of(1, 2, 3), value -> {
            if (value == 2) { throw failure; }
            return value * 10;
        });
        assertEquals(3, results.size());
        assertEquals(0, results.get(0).index());
        assertEquals(10, results.get(0).value());
        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertEquals(1, results.get(1).index());
        assertSame(failure, results.get(1).error());
        assertNull(results.get(1).value());
        assertEquals(30, results.get(2).value());
        assertEquals(2, results.get(2).index());
    }

    @Test
    void concurrentFailureDoesNotDestroyOtherResults() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Exception failure = new Exception("checked task error");
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(List.of(1, 2, 3), value -> {
                if (value == 2) { throw failure; }
                return value * 10;
            }, executor);
            assertEquals(3, results.size());
            assertEquals(10, results.get(0).value());
            assertEquals(0, results.get(0).index());
            assertNull(results.get(0).error());
            assertFalse(results.get(1).isSuccess());
            assertSame(failure, results.get(1).error());
            assertEquals(1, results.get(1).index());
            assertEquals(30, results.get(2).value());
            assertEquals(2, results.get(2).index());
            assertEquals(99, executor.submit(() -> 99).get());
        } finally {
            close(executor);
        }
        assertTrue(executor.isTerminated());
    }

    @Test
    void preservesOrderWhenSecondFinishesBeforeFirst() throws Exception {
        CountDownLatch secondCompletedWork = new CountDownLatch(1);
        ExecutorService executor = new ThreadPoolExecutor(2, 2, 0,
                TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>()) {
            @Override
            protected void afterExecute(Runnable task, Throwable error) {
                super.afterExecute(task, error);
                if (task instanceof Future<?>) {
                    try {
                        if (Integer.valueOf(20).equals(((Future<?>) task).get())) {
                            // Future второй задачи уже завершён; только теперь выпускаем первую.
                            secondCompletedWork.countDown();
                        }
                    } catch (InterruptedException cause) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException cause) {
                        // Ошибку задачи проверит основной поток через TaskResult.
                    }
                }
            }
        };
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(List.of(1, 2), value -> {
                if (value == 1) {
                    if (!secondCompletedWork.await(3, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Вторая задача не запустилась");
                    }
                    return 10;
                }
                return 20;
            }, executor);
            assertEquals(10, results.get(0).value());
            assertEquals(20, results.get(1).value());
            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());
        } finally {
            close(executor);
        }
    }

    @Test
    void bothMethodsKeepMutableInputUnchanged() throws Exception {
        List<Integer> input = new ArrayList<>(List.of(3, 1, 2));
        List<Integer> before = new ArrayList<>(input);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> sequential = processor.processSequentially(input, value -> value * 2);
            List<TaskResult<Integer>> concurrent = processor.processConcurrently(input, value -> value * 2, executor);
            assertEquals(before, input);
            for (int i = 0; i < before.size(); i++) {
                assertEquals(before.get(i) * 2, sequential.get(i).value());
                assertEquals(sequential.get(i).value(), concurrent.get(i).value());
            }
        } finally {
            close(executor);
        }
    }

    @Test
    void sequentialInterruptionRestoresFlagAndStopsProcessing() {
        try {
            CancellationException error = assertThrows(CancellationException.class,
                    () -> processor.processSequentially(List.of(1, 2), value -> {
                        throw new InterruptedException("stop");
                    }));
            assertInstanceOf(InterruptedException.class, error.getCause());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted(); // Не оставляем флаг прерывания потоку JUnit.
        }
    }

    @Test
    void rejectsSubmissionToShutdownExecutor() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        executor.shutdown();
        try {
            assertThrows(RejectedExecutionException.class,
                    () -> processor.processConcurrently(List.of(1), value -> value, executor));
        } finally {
            close(executor);
        }
    }

    // Позволяет проверить состояние Future, не заставляя задачи менять общий список.
    private static final class TrackingExecutor extends ThreadPoolExecutor {
        private final List<Future<?>> tasks = new CopyOnWriteArrayList<>();
        private final CountDownLatch submitted = new CountDownLatch(3);

        TrackingExecutor() {
            super(2, 2, 0, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
        }

        @Override
        protected <V> RunnableFuture<V> newTaskFor(Callable<V> callable) {
            RunnableFuture<V> future = super.newTaskFor(callable);
            tasks.add(future);
            submitted.countDown();
            return future;
        }
    }

    @Test
    void callerInterruptionCancelsRunningAndQueuedFutures() throws Exception {
        TrackingExecutor workers = new TrackingExecutor();
        ExecutorService caller = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(2);
        CountDownLatch interrupted = new CountDownLatch(2);
        CountDownLatch neverReleased = new CountDownLatch(1);
        try {
            Future<Boolean> callerResult = caller.submit(() -> {
                try {
                    processor.processConcurrently(List.of(1, 2, 3), value -> {
                        started.countDown();
                        try {
                            neverReleased.await();
                            return value;
                        } catch (InterruptedException error) {
                            interrupted.countDown();
                            throw error;
                        }
                    }, workers);
                    return false;
                } catch (InterruptedException expected) {
                    return true;
                }
            });
            assertTrue(workers.submitted.await(3, TimeUnit.SECONDS));
            assertTrue(started.await(3, TimeUnit.SECONDS));
            caller.shutdownNow();
            assertTrue(callerResult.get(3, TimeUnit.SECONDS));
            assertTrue(interrupted.await(3, TimeUnit.SECONDS));
            assertEquals(3, workers.tasks.size());
            for (Future<?> future : workers.tasks) {
                assertTrue(future.isCancelled());
            }
            assertFalse(workers.isShutdown());
        } finally {
            neverReleased.countDown();
            caller.shutdownNow();
            workers.shutdownNow();
            close(caller);
            close(workers);
        }
    }
}

package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Не владеет переданным executor и не завершает его. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            try {
                results.add(TaskResult.success(i, function.apply(inputs.get(i))));
            } catch (InterruptedException cause) {
                // Сигнатура последовательного метода не разрешает checked-исключение.
                Thread.currentThread().interrupt();
                CancellationException cancellation = new CancellationException("Processing interrupted");
                cancellation.initCause(cause);
                throw cancellation;
            } catch (Exception error) {
                results.add(TaskResult.failure(i, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");
        List<Future<R>> futures = new ArrayList<>();
        List<TaskResult<R>> results = new ArrayList<>();
        try {
            checkInterrupted();
            for (T input : inputs) {
                checkInterrupted();
                Callable<R> task = () -> function.apply(input);
                futures.add(executor.submit(task));
            }
            // Сначала отправляем все задачи; затем читаем futures в порядке входа.
            for (int i = 0; i < futures.size(); i++) {
                checkInterrupted();
                try {
                    results.add(TaskResult.success(i, futures.get(i).get()));
                } catch (ExecutionException error) {
                    Throwable cause = error.getCause();
                    if (cause instanceof Error) {
                        throw (Error) cause;
                    }
                    Exception failure = cause instanceof Exception
                            ? (Exception) cause : error;
                    results.add(TaskResult.failure(i, failure));
                } catch (CancellationException error) {
                    results.add(TaskResult.failure(i, error));
                }
            }
            return results;
        } catch (InterruptedException error) {
            cancelUnfinished(futures);
            throw error;
        } catch (RuntimeException | Error error) {
            // Например, executor отклонил отправку после принятия части задач.
            cancelUnfinished(futures);
            throw error;
        }
    }

    private void checkInterrupted() throws InterruptedException {
        if (Thread.interrupted()) {
            throw new InterruptedException("Processing interrupted");
        }
    }

    private void cancelUnfinished(List<Future<R>> futures) {
        for (Future<R> future : futures) {
            if (!future.isDone()) {
                future.cancel(true);
            }
        }
    }
}

package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {

        List<TaskResult<R>> results = new ArrayList<>();
        int index = 0;
        for (T input : inputs) {
            results.add(processOne(index, input, function));
            index++;
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {

        List<Future<TaskResult<R>>> futures = new ArrayList<>();
        int index = 0;
        for (T input : inputs) {
            int taskIndex = index;
            Callable<TaskResult<R>> task =
                    () -> processOne(taskIndex, input, function);
            futures.add(executor.submit(task));
            index++;
        }

        List<TaskResult<R>> results = new ArrayList<>();
        try {
            for (Future<TaskResult<R>> future : futures) {
                results.add(future.get());
            }
        } catch (InterruptedException e) {
            for (Future<TaskResult<R>> future : futures) {
                future.cancel(true);
            }
            throw e;
        } catch (ExecutionException e) {
            throw new IllegalStateException(
                    "Unexpected failure while processing an input", e.getCause());
        }
        return results;
    }

    private TaskResult<R> processOne(
            int index, T input, TaskFunction<T, R> function) {

        R value;
        try {
            value = function.apply(input);
        } catch (Exception e) {
            return TaskResult.failure(index, e);
        }
        return TaskResult.success(index, value);
    }
}
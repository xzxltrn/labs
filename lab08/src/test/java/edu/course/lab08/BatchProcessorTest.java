package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchProcessorTest {

    private final BatchProcessor<int[], ArrayStatistics> processor =
            new BatchProcessor<>();

    @Test
    void returnsEmptyResultsForEmptyInput() throws InterruptedException {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            assertTrue(processor.processSequentially(
                    List.of(), ArrayStatistics::calculate).isEmpty());
            assertTrue(processor.processConcurrently(
                    List.of(), ArrayStatistics::calculate, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void keepsSuccessfulResultsAroundOneFailureAndPreservesInput()
            throws InterruptedException {
        int[] first = {2, 3};
        int[] invalid = {};
        int[] last = {6, 8};
        List<int[]> inputs = new ArrayList<>(List.of(first, invalid, last));

        assertMixedResults(processor.processSequentially(
                inputs, ArrayStatistics::calculate));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertMixedResults(processor.processConcurrently(
                    inputs, ArrayStatistics::calculate, executor));

            assertEquals(List.of(first, invalid, last), inputs);
            assertArrayEquals(new int[]{2, 3}, first);
            assertArrayEquals(new int[]{}, invalid);
            assertArrayEquals(new int[]{6, 8}, last);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    void returnsResultsInInputOrderWhenSecondTaskFinishesFirst()
            throws InterruptedException {
        CountDownLatch taskFinished = new CountDownLatch(1);
        ExecutorService executor = new ThreadPoolExecutor(
                2, 2, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>()) {
            @Override
            protected void afterExecute(Runnable task, Throwable failure) {
                taskFinished.countDown();
            }
        };

        int[] first = {2, 3};
        int[] second = {6, 8};
        try {
            List<TaskResult<ArrayStatistics>> results =
                    processor.processConcurrently(List.of(first, second), values -> {
                        if (values == first
                                && !taskFinished.await(5, TimeUnit.SECONDS)) {
                            throw new IllegalStateException(
                                    "The second task did not finish in time");
                        }
                        return ArrayStatistics.calculate(values);
                    }, executor);

            assertEquals(2, results.size());
            assertSuccess(results.get(0), 0, new ArrayStatistics(5, 2.5));
            assertSuccess(results.get(1), 1, new ArrayStatistics(14, 7.0));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void cancelsRunningTaskWhenCallerIsInterrupted() throws Exception {
        CountDownLatch workerStarted = new CountDownLatch(1);
        CountDownLatch workerInterrupted = new CountDownLatch(1);
        CountDownLatch allowWorkerToFinish = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();

        FutureTask<Void> call = new FutureTask<>(() -> {
            assertThrows(InterruptedException.class, () ->
                    processor.processConcurrently(List.of(new int[]{2, 3}), values -> {
                        workerStarted.countDown();
                        try {
                            allowWorkerToFinish.await();
                        } catch (InterruptedException e) {
                            workerInterrupted.countDown();
                            throw e;
                        }
                        return ArrayStatistics.calculate(values);
                    }, executor));
            return null;
        });

        Thread caller = new Thread(call);
        caller.start();
        try {
            assertTrue(workerStarted.await(5, TimeUnit.SECONDS));
            caller.interrupt();

            call.get(5, TimeUnit.SECONDS);
            assertTrue(workerInterrupted.await(5, TimeUnit.SECONDS));
        } finally {
            allowWorkerToFinish.countDown();
            caller.interrupt();
            executor.shutdownNow();
        }
    }

    private static void assertMixedResults(
            List<TaskResult<ArrayStatistics>> results) {
        assertEquals(3, results.size());
        assertSuccess(results.get(0), 0, new ArrayStatistics(5, 2.5));

        TaskResult<ArrayStatistics> failure = results.get(1);
        assertEquals(1, failure.index());
        assertFalse(failure.isSuccess());
        assertTrue(failure.error() instanceof IllegalArgumentException);

        assertSuccess(results.get(2), 2, new ArrayStatistics(14, 7.0));
    }

    private static void assertSuccess(
            TaskResult<ArrayStatistics> result, int index, ArrayStatistics value) {
        assertTrue(result.isSuccess());
        assertEquals(index, result.index());
        assertEquals(value, result.value());
    }
}
package edu.course.lab08;

public record ArrayStatistics(long sum, double average) {

    public static ArrayStatistics calculate(int[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Expected a non-empty array");
        }

        long sum = 0;
        for (int value : values) {
            sum += value;
        }

        return new ArrayStatistics(sum, (double) sum / values.length);
    }
}
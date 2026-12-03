package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class DataAnalytics {
    private DataAnalytics() {
    }

    public static List<DataSample> filterByStatus(
            List<DataSample> samples, String status) {
        return samples.stream()
                .filter(sample -> sample.status().equals(status))
                .toList();
    }

    public static List<String> sortedNormalizedLabels(List<DataSample> samples) {
        return samples.stream()
                .map(DataSample::label)
                .map(String::strip)
                .map(label -> label.toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public static Map<String, Long> countBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::source, TreeMap::new, Collectors.counting()));
    }

    public static Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        return samples.stream()
                .max(Comparator.comparingInt(DataSample::featureCount));
    }

    public static List<DataSample> sortedByFeatureCountAndLabel(
            List<DataSample> samples) {
        return samples.stream()
                .sorted(Comparator.comparingInt(DataSample::featureCount)
                        .thenComparing(DataSample::label))
                .toList();
    }

    public static Map<String, Double> averageFeatureCountBySource(
            List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::source, TreeMap::new,
                        Collectors.averagingInt(DataSample::featureCount)));
    }
}
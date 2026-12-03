package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {
    private static final DataSample ZEBRA = new DataSample("READY", "CSV", "Zebra", 3);
    private static final DataSample BEAR = new DataSample("NEW", "API", "Bear", 2);
    private static final DataSample ANT = new DataSample("READY", "CSV", "Ant", 3);

    @Test
    void handlesEmptyInput() {
        List<DataSample> empty = List.of();

        assertEquals(List.of(), DataAnalytics.filterByStatus(empty, "READY"));
        assertEquals(List.of(), DataAnalytics.sortedNormalizedLabels(empty));
        assertEquals(Map.of(), DataAnalytics.countBySource(empty));
        assertTrue(DataAnalytics.maxByFeatureCount(empty).isEmpty());
        assertEquals(List.of(), DataAnalytics.sortedByFeatureCountAndLabel(empty));
    }

    @Test
    void handlesOneSample() {
        List<DataSample> input = List.of(BEAR);

        assertEquals(input, DataAnalytics.filterByStatus(input, "NEW"));
        assertEquals(List.of(), DataAnalytics.filterByStatus(input, "READY"));
        assertEquals(List.of("bear"), DataAnalytics.sortedNormalizedLabels(input));
        assertEquals(Map.of("API", 1L), DataAnalytics.countBySource(input));
        assertEquals(Optional.of(BEAR), DataAnalytics.maxByFeatureCount(input));
        assertEquals(input, DataAnalytics.sortedByFeatureCountAndLabel(input));
    }

    @Test
    void filtersByStatusAndCountsSeveralSources() {
        List<DataSample> input = List.of(ZEBRA, BEAR, ANT);

        assertEquals(List.of(ZEBRA, ANT), DataAnalytics.filterByStatus(input, "READY"));

        Map<String, Long> counts = DataAnalytics.countBySource(input);
        assertEquals(Map.of("API", 1L, "CSV", 2L), counts);
        assertEquals(List.of("API", "CSV"), new ArrayList<>(counts.keySet()));
    }

    @Test
    void normalizesLabelsAndSortsThem() {
        DataSample padded = new DataSample("READY", "CSV", "  APPLE  ", 4);

        assertEquals(List.of("apple", "bear", "zebra"),
                DataAnalytics.sortedNormalizedLabels(List.of(ZEBRA, padded, BEAR)));
    }

    @Test
    void usesLabelWhenFeatureCountsAreEqualAndKeepsInputUnchanged() {
        List<DataSample> original = List.of(ZEBRA, BEAR, ANT);
        List<DataSample> input = new ArrayList<>(original);

        assertEquals(List.of(BEAR, ANT, ZEBRA),
                DataAnalytics.sortedByFeatureCountAndLabel(input));
        assertEquals(Optional.of(ZEBRA),
                DataAnalytics.maxByFeatureCount(List.of(BEAR, ZEBRA)));
        assertEquals(original, input);
    }

    @Test
    void averagesFeatureCountsBySource() {
        DataSample fox = new DataSample("NEW", "CSV", "Fox", 4);

        assertEquals(Map.of("API", 2.0, "CSV", 3.5),
                DataAnalytics.averageFeatureCountBySource(List.of(ZEBRA, BEAR, fox)));
    }
}
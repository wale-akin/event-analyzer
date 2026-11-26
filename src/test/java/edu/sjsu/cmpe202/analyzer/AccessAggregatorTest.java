package edu.sjsu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccessAggregatorTest {

    @Test
    void summarizesEachDoor() {
        Aggregator access = new AccessAggregator();
        access.add(attempt("user-42", "door-A", "DENIED", "30"));
        access.add(attempt("user-42", "door-A", "DENIED", "28"));
        access.add(attempt("user-17", "door-B", "GRANTED", "12"));
        access.add(attempt("user-42", "door-A", "DENIED", "35"));
        access.add(attempt("user-08", "door-A", "GRANTED", "18"));
        Map<String, Object> result = access.result();
        assertEquals(Map.of(
                "decision_times", Map.of("min", 18L, "50_percentile", 28L, "90_percentile", 35L,
                        "99_percentile", 35L, "max", 35L),
                "results", Map.of("GRANTED", 1L, "DENIED", 3L),
                "flagged_users", List.of("user-42")), result.get("door-A"));
        assertEquals(Map.of(
                "decision_times", Map.of("min", 12L, "50_percentile", 12L, "90_percentile", 12L,
                        "99_percentile", 12L, "max", 12L),
                "results", Map.of("GRANTED", 1L, "DENIED", 0L),
                "flagged_users", List.of()), result.get("door-B"));
    }

    @Test
    void flagsCountDeniedAttemptsPerDoorOnly() {
        Aggregator access = new AccessAggregator();
        access.add(attempt("user-42", "door-A", "DENIED", "10"));
        access.add(attempt("user-42", "door-A", "DENIED", "10"));
        access.add(attempt("user-42", "door-A", "GRANTED", "10"));
        access.add(attempt("user-42", "door-B", "DENIED", "10"));
        Map<String, Object> result = access.result();
        assertEquals(List.of(), ((Map<?, ?>) result.get("door-A")).get("flagged_users"));
        assertEquals(List.of(), ((Map<?, ?>) result.get("door-B")).get("flagged_users"));
    }

    private static Map<String, String> attempt(String user, String door, String result, String duration_ms) {
        return Map.of("user", user, "door", door, "result", result, "duration_ms", duration_ms);
    }
}

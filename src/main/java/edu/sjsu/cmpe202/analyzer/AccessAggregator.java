package edu.sjsu.cmpe202.analyzer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class AccessAggregator implements Aggregator {

    private static final int FLAG_THRESHOLD = 3;

    private final Map<String, List<Map<String, String>>> attempts_by_door = new TreeMap<>();

    @Override
    public String name() {
        return "access";
    }

    @Override
    public void add(Map<String, String> fields) {
        attempts_by_door.computeIfAbsent(fields.get("door"), k -> new ArrayList<>()).add(fields);
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        attempts_by_door.forEach((door, attempts) -> {
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("decision_times", decisionTimes(attempts));
            summary.put("results", Map.of(
                    "GRANTED", countResult(attempts, "GRANTED"),
                    "DENIED", countResult(attempts, "DENIED")));
            summary.put("flagged_users", flaggedUsers(attempts));
            result.put(door, summary);
        });
        return result;
    }

    private static Map<String, Long> decisionTimes(List<Map<String, String>> attempts) {
        List<Long> sorted = attempts.stream().map(a -> Long.parseLong(a.get("duration_ms"))).sorted().toList();
        Map<String, Long> times = new LinkedHashMap<>();
        times.put("min", sorted.get(0));
        times.put("50_percentile", Stats.percentile(sorted, 50));
        times.put("90_percentile", Stats.percentile(sorted, 90));
        times.put("99_percentile", Stats.percentile(sorted, 99));
        times.put("max", sorted.get(sorted.size() - 1));
        return times;
    }

    private static long countResult(List<Map<String, String>> attempts, String result) {
        return attempts.stream().filter(a -> a.get("result").equals(result)).count();
    }

    private static List<String> flaggedUsers(List<Map<String, String>> attempts) {
        Map<String, Long> denied_per_user = attempts.stream()
                .filter(a -> a.get("result").equals("DENIED"))
                .collect(Collectors.groupingBy(a -> a.get("user"), TreeMap::new, Collectors.counting()));
        return denied_per_user.entrySet().stream()
                .filter(entry -> entry.getValue() >= FLAG_THRESHOLD)
                .map(Map.Entry::getKey)
                .toList();
    }
}

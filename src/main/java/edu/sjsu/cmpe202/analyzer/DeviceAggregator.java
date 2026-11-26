package edu.sjsu.cmpe202.analyzer;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class DeviceAggregator implements Aggregator {

    private final Map<String, Map<String, Integer>> counts = new TreeMap<>();

    @Override
    public String name() {
        return "devices";
    }

    @Override
    public void add(Map<String, String> fields) {
        counts.computeIfAbsent(fields.get("device"), k -> new HashMap<>())
                .merge(fields.get("severity"), 1, Integer::sum);
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        if (counts.isEmpty()) {
            return result;
        }
        Map<String, Integer> by_severity = new LinkedHashMap<>();
        DeviceClassifier.SEVERITIES.forEach(severity -> by_severity.put(severity, 0));
        Map<String, Object> by_device = new LinkedHashMap<>();
        counts.forEach((device, severity_counts) -> {
            severity_counts.forEach((severity, count) -> by_severity.merge(severity, count, Integer::sum));
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("total", severity_counts.values().stream().mapToInt(Integer::intValue).sum());
            summary.put("most_frequent_severity", mostFrequent(severity_counts));
            by_device.put(device, summary);
        });
        result.put("by_severity", by_severity);
        result.put("by_device", by_device);
        return result;
    }

    private static String mostFrequent(Map<String, Integer> severity_counts) {
        String best = null;
        int best_count = 0;
        for (String severity : DeviceClassifier.SEVERITIES) {
            int count = severity_counts.getOrDefault(severity, 0);
            if (count > best_count) {
                best = severity;
                best_count = count;
            }
        }
        return best;
    }
}

package edu.sjsu.cmpe202.analyzer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SensorAggregator implements Aggregator {

    private final Map<String, List<Double>> readings = new TreeMap<>();

    @Override
    public String name() {
        return "sensors";
    }

    @Override
    public void add(Map<String, String> fields) {
        readings.computeIfAbsent(fields.get("sensor"), k -> new ArrayList<>())
                .add(Double.parseDouble(fields.get("reading")));
    }

    @Override
    public Map<String, Object> result() {
        Map<String, Object> result = new LinkedHashMap<>();
        readings.forEach((sensor, values) -> {
            List<Double> sorted = values.stream().sorted().toList();
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("count", sorted.size());
            summary.put("minimum", Stats.round1(sorted.get(0)));
            summary.put("median", Stats.round1(Stats.median(sorted)));
            summary.put("average", Stats.round1(Stats.average(sorted)));
            summary.put("maximum", Stats.round1(sorted.get(sorted.size() - 1)));
            summary.put("std_dev", Stats.round1(Stats.stdDev(sorted)));
            result.put(sensor, summary);
        });
        return result;
    }
}

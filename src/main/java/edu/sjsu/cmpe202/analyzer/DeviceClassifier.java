package edu.sjsu.cmpe202.analyzer;

import java.util.List;
import java.util.Map;

public class DeviceClassifier implements Classifier {

    static final List<String> SEVERITIES = List.of("CRITICAL", "ERROR", "WARN", "INFO");

    @Override
    public boolean matches(Map<String, String> fields) {
        return fields.containsKey("device") && SEVERITIES.contains(fields.getOrDefault("severity", ""));
    }
}

package edu.sjsu.cmpe202.analyzer;

import java.util.Map;
import java.util.Set;

public class AccessClassifier implements Classifier {

    private static final Set<String> RESULTS = Set.of("GRANTED", "DENIED");

    @Override
    public boolean matches(Map<String, String> fields) {
        return fields.containsKey("user")
                && fields.containsKey("door")
                && RESULTS.contains(fields.getOrDefault("result", ""))
                && isInteger(fields.get("duration_ms"));
    }

    private static boolean isInteger(String value) {
        try {
            Long.parseLong(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

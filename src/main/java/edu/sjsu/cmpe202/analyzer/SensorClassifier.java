package edu.sjsu.cmpe202.analyzer;

import java.util.Map;
import java.util.regex.Pattern;

public class SensorClassifier implements Classifier {

    private static final Pattern NUMBER = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");

    @Override
    public boolean matches(Map<String, String> fields) {
        String reading = fields.get("reading");
        return fields.containsKey("sensor")
                && reading != null
                && NUMBER.matcher(reading).matches()
                && Double.isFinite(Double.parseDouble(reading));
    }
}

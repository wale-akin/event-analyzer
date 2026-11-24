package edu.sjsu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassifierTest {

    @Test
    void sensorNeedsFiniteNumericReading() {
        Classifier sensor = new SensorClassifier();
        assertTrue(sensor.matches(Map.of("sensor", "temp", "reading", "21.5")));
        assertTrue(sensor.matches(Map.of("sensor", "temp", "reading", "-4e2")));
        for (String bad : List.of("abc", "NaN", "Infinity", "0x10", "21.5f", "1e999", "")) {
            assertFalse(sensor.matches(Map.of("sensor", "temp", "reading", bad)), bad);
        }
        assertFalse(sensor.matches(Map.of("reading", "21.5")));
    }

    @Test
    void deviceNeedsExactSeverityAndDevice() {
        Classifier device = new DeviceClassifier();
        assertTrue(device.matches(Map.of("severity", "WARN", "device", "t1")));
        assertFalse(device.matches(Map.of("severity", "info", "device", "t1")));
        assertFalse(device.matches(Map.of("severity", "DEBUG", "device", "t1")));
        assertFalse(device.matches(Map.of("severity", "WARN")));
        assertFalse(device.matches(Map.of("device", "t1")));
    }

    @Test
    void accessNeedsAllFourKeysWithValidValues() {
        Classifier access = new AccessClassifier();
        assertTrue(access.matches(accessFields("GRANTED", "12")));
        assertFalse(access.matches(accessFields("granted", "12")));
        assertFalse(access.matches(accessFields("DENIED", "12.5")));
        assertFalse(access.matches(accessFields("DENIED", "fast")));
        assertFalse(access.matches(Map.of("door", "door-A", "result", "DENIED", "duration_ms", "30")));
    }

    private static Map<String, String> accessFields(String result, String duration_ms) {
        return Map.of("user", "user-42", "door", "door-A", "result", result, "duration_ms", duration_ms);
    }
}

package edu.sjsu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceAggregatorTest {

    @Test
    void tiesGoToHigherSeverity() {
        Aggregator devices = new DeviceAggregator();
        devices.add(event("INFO", "thermostat-01"));
        devices.add(event("ERROR", "door-lock-07"));
        devices.add(event("WARN", "thermostat-01"));
        devices.add(event("CRITICAL", "door-lock-07"));
        Map<String, Object> result = devices.result();
        assertEquals(Map.of("CRITICAL", 1, "ERROR", 1, "WARN", 1, "INFO", 1), result.get("by_severity"));
        assertEquals(Map.of(
                "thermostat-01", Map.of("total", 2, "most_frequent_severity", "WARN"),
                "door-lock-07", Map.of("total", 2, "most_frequent_severity", "CRITICAL")), result.get("by_device"));
    }

    @Test
    void higherCountBeatsHigherSeverityAndMissingSeveritiesAreZero() {
        Aggregator devices = new DeviceAggregator();
        devices.add(event("INFO", "t1"));
        devices.add(event("INFO", "t1"));
        devices.add(event("ERROR", "t1"));
        Map<String, Object> result = devices.result();
        assertEquals(Map.of("CRITICAL", 0, "ERROR", 1, "WARN", 0, "INFO", 2), result.get("by_severity"));
        assertEquals(Map.of("t1", Map.of("total", 3, "most_frequent_severity", "INFO")), result.get("by_device"));
    }

    @Test
    void emptyInputGivesEmptyResult() {
        assertTrue(new DeviceAggregator().result().isEmpty());
    }

    private static Map<String, String> event(String severity, String device) {
        return Map.of("severity", severity, "device", device);
    }
}

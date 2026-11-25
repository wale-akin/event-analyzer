package edu.sjsu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensorAggregatorTest {

    @Test
    void summarizesReadingsPerSensor() {
        Aggregator sensors = new SensorAggregator();
        sensors.add(Map.of("sensor", "temperature_celsius", "reading", "21.5"));
        sensors.add(Map.of("sensor", "humidity_percent", "reading", "45"));
        sensors.add(Map.of("sensor", "temperature_celsius", "reading", "25.0"));
        Map<String, Object> result = sensors.result();
        assertEquals(Map.of("count", 2, "minimum", 21.5, "median", 23.3, "average", 23.3, "maximum", 25L, "std_dev", 1.8),
                result.get("temperature_celsius"));
        assertEquals(Map.of("count", 1, "minimum", 45L, "median", 45L, "average", 45L, "maximum", 45L, "std_dev", 0L),
                result.get("humidity_percent"));
    }

    @Test
    void emptyInputGivesEmptyResult() {
        assertTrue(new SensorAggregator().result().isEmpty());
    }
}

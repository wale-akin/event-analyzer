package edu.sjsu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatsTest {

    @Test
    void medianStdDevAndRounding() {
        assertEquals(2.0, Stats.median(List.of(1.0, 2.0, 3.0)));
        assertEquals(2.5, Stats.median(List.of(1.0, 2.0, 3.0, 4.0)));
        assertEquals(2.0, Stats.stdDev(List.of(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0)));
        assertEquals(2L, Stats.percentile(List.of(1L, 2L, 3L, 4L), 50));
        assertEquals(4L, Stats.percentile(List.of(1L, 2L, 3L, 4L), 90));
        assertEquals(7L, Stats.percentile(List.of(7L), 99));
        assertEquals(40L, Stats.round1(40.0));
        assertEquals(23.3, Stats.round1(23.25));
    }
}

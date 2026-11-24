package edu.sjsu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyValueLineParserTest {

    private final LineParser parser = new KeyValueLineParser();

    @Test
    void parsesQuotedValuesAndExtraKeys() {
        Map<String, String> fields = parser.parse(
                "ts=2024-05-10T08:00:20Z severity=ERROR device=door-lock-07 msg=\"Latch jammed\" code=E41").orElseThrow();
        assertEquals(5, fields.size());
        assertEquals("ERROR", fields.get("severity"));
        assertEquals("Latch jammed", fields.get("msg"));
        assertEquals("E41", fields.get("code"));
    }

    @Test
    void returnsEmptyForBlankOrNullLine() {
        assertTrue(parser.parse(null).isEmpty());
        assertTrue(parser.parse("   ").isEmpty());
    }

    @Test
    void rejectsTokenWithoutKeyOrEquals() {
        assertTrue(parser.parse("ts=1 ###CORRUPTED LINE### !!!").isEmpty());
        assertTrue(parser.parse("ts=1 =value").isEmpty());
    }

    @Test
    void rejectsBadlyQuotedValue() {
        assertTrue(parser.parse("ts=1 msg=\"never closed").isEmpty());
        assertTrue(parser.parse("ts=1 msg=\"ab\"cd").isEmpty());
    }
}

package edu.sjsu.cmpe202.analyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {

    @TempDir
    Path tmp;

    @Test
    void missingOrNonexistentFileExitsWithOne() {
        assertEquals(1, Main.run(new String[]{}));
        assertEquals(1, Main.run(new String[]{"--file", tmp.resolve("nope.txt").toString()}));
    }

    @Test
    void writesJsonReportsToOutdir() throws IOException {
        Path input = tmp.resolve("events.txt");
        Files.writeString(input, "ts=1 sensor=temp reading=40\nts=2 ###CORRUPTED LINE###\n");
        Path out_dir = tmp.resolve("results");
        assertEquals(0, Main.run(new String[]{"--file", input.toString(), "--outdir", out_dir.toString()}));
        String expected = """
                {
                  "temp": {
                    "count": 1,
                    "minimum": 40,
                    "median": 40,
                    "average": 40,
                    "maximum": 40,
                    "std_dev": 0
                  }
                }
                """;
        assertEquals(expected, Files.readString(out_dir.resolve("sensors.json")));
        assertEquals("{}\n", Files.readString(out_dir.resolve("devices.json")));
        assertEquals("{}\n", Files.readString(out_dir.resolve("access.json")));
    }
}

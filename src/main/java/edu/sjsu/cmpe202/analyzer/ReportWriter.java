package edu.sjsu.cmpe202.analyzer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public interface ReportWriter {
    void write(Path out_dir, String name, Map<String, Object> data) throws IOException;
}

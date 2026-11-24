package edu.sjsu.cmpe202.analyzer;

import java.util.Map;
import java.util.Optional;

public interface LineParser {
    Optional<Map<String, String>> parse(String line);
}

package edu.sjsu.cmpe202.analyzer;

import java.util.Map;

public interface Aggregator {
    String name();

    void add(Map<String, String> fields);

    Map<String, Object> result();
}

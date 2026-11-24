package edu.sjsu.cmpe202.analyzer;

import java.util.Map;

public interface Classifier {
    boolean matches(Map<String, String> fields);
}

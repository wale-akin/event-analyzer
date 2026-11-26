package edu.sjsu.cmpe202.analyzer;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AnalyzerFactory {

    private AnalyzerFactory() {
    }

    public static LineParser createParser() {
        return new KeyValueLineParser();
    }

    public static Map<Classifier, Aggregator> createPipeline() {
        Map<Classifier, Aggregator> pipeline = new LinkedHashMap<>();
        pipeline.put(new SensorClassifier(), new SensorAggregator());
        pipeline.put(new DeviceClassifier(), new DeviceAggregator());
        pipeline.put(new AccessClassifier(), new AccessAggregator());
        return pipeline;
    }

    public static List<ReportWriter> createWriters() {
        return List.of(new JsonReportWriter());
    }
}

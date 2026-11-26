package edu.sjsu.cmpe202.analyzer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Main {

    private static final Set<String> OPTIONS = Set.of("--file", "--outdir");
    private static final String USAGE = "Usage: java -jar analyzer.jar --file <events.txt> [--outdir <directory>]";

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        Map<String, String> options = new HashMap<>();
        for (int i = 0; i < args.length; i += 2) {
            if (!OPTIONS.contains(args[i]) || i + 1 == args.length) {
                return fail("invalid argument " + args[i]);
            }
            options.put(args[i], args[i + 1]);
        }
        if (!options.containsKey("--file")) {
            return fail("--file is required");
        }
        Path input = Path.of(options.get("--file"));
        if (!Files.isRegularFile(input)) {
            return fail("file not found: " + input);
        }
        Path out_dir = Path.of(options.getOrDefault("--outdir", "."));
        LineParser parser = AnalyzerFactory.createParser();
        Map<Classifier, Aggregator> pipeline = AnalyzerFactory.createPipeline();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(input), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parser.parse(line).ifPresent(fields -> route(pipeline, fields));
            }
            for (ReportWriter writer : AnalyzerFactory.createWriters()) {
                for (Aggregator aggregator : pipeline.values()) {
                    writer.write(out_dir, aggregator.name(), aggregator.result());
                }
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            return 2;
        }
        return 0;
    }

    private static void route(Map<Classifier, Aggregator> pipeline, Map<String, String> fields) {
        pipeline.entrySet().stream()
                .filter(entry -> entry.getKey().matches(fields))
                .findFirst()
                .ifPresent(entry -> entry.getValue().add(fields));
    }

    private static int fail(String message) {
        System.err.println("Error: " + message);
        System.err.println(USAGE);
        return 1;
    }
}

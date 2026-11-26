package edu.sjsu.cmpe202.analyzer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class JsonReportWriter implements ReportWriter {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    @Override
    public void write(Path out_dir, String name, Map<String, Object> data) throws IOException {
        Files.createDirectories(out_dir);
        Files.writeString(out_dir.resolve(name + ".json"), gson.toJson(data) + "\n");
    }
}

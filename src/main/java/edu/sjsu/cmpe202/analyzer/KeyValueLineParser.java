package edu.sjsu.cmpe202.analyzer;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class KeyValueLineParser implements LineParser {

    @Override
    public Optional<Map<String, String>> parse(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }
        Map<String, String> fields = new HashMap<>();
        int len = line.length();
        int pos = 0;
        while (pos < len) {
            if (line.charAt(pos) == ' ') {
                pos++;
                continue;
            }
            int eq_pos = line.indexOf('=', pos);
            int space_pos = line.indexOf(' ', pos);
            if (eq_pos <= pos || (space_pos != -1 && space_pos < eq_pos)) {
                return Optional.empty();
            }
            int value_start = eq_pos + 1;
            int value_end;
            if (value_start < len && line.charAt(value_start) == '"') {
                int close_pos = line.indexOf('"', value_start + 1);
                if (close_pos == -1 || (close_pos + 1 < len && line.charAt(close_pos + 1) != ' ')) {
                    return Optional.empty();
                }
                fields.put(line.substring(pos, eq_pos), line.substring(value_start + 1, close_pos));
                value_end = close_pos + 1;
            } else {
                value_end = space_pos == -1 ? len : space_pos;
                fields.put(line.substring(pos, eq_pos), line.substring(value_start, value_end));
            }
            pos = value_end;
        }
        return Optional.of(fields);
    }
}

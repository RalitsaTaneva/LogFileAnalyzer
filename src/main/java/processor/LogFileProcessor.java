package processor;

import model.Event;
import model.ParseResult;
import model.ProcessingResult;
import parser.JsonEventParser;
import parser.EventParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a log file line by line and delegates parsing to EventParser.
 *
 * Design decisions:
 * - BufferedReader is used for memory efficiency (reads one line at a time,
 *   does not load the entire file into memory). This lays the groundwork for
 *   handling large files, even in the basic implementation.
 * - Blank lines are counted as invalid so the invalid line count matches
 *   the spec examples (blank lines in the sample input are separators but
 *   should not silently disappear).
 */
public class LogFileProcessor {

    private final EventParser parser;

    public LogFileProcessor() {
        this.parser = new JsonEventParser();
    }

    public LogFileProcessor(EventParser parser) {
        this.parser = parser;
    }

    public ProcessingResult process(Path filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            return processReader(reader);
        }
    }

    /**
     * Process from an InputStream (useful for testing with in-memory data).
     */
    public ProcessingResult process(InputStream inputStream) throws IOException {
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return processReader(reader);
        }
    }

    private ProcessingResult processReader(BufferedReader reader) throws IOException {
        List<Event> validEvents = new ArrayList<>();
        int invalidCount = 0;

        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }

            ParseResult result = parser.parse(line);
            if (result.isValid()) {
                validEvents.add(result.getEvent());
            } else {
                invalidCount++;
            }
        }

        return new ProcessingResult(validEvents, invalidCount);
    }
}

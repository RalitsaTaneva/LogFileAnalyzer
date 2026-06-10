import model.EventStatistics;
import parser.JsonEventParser;
import processor.LogFileProcessor;
import model.ProcessingResult;
import reporter.SimpleStatisticsReporter;
import reporter.StatisticsReporter;
import calculator.StatisticsCalculator;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) {

        String fileName = "events.log";
        Path filePath = Paths.get("src/main/resources", fileName);

        System.out.println("Starting Log Processing for: " + filePath.toAbsolutePath());

        JsonEventParser parser = new JsonEventParser();
        LogFileProcessor processor = new LogFileProcessor(parser);
        StatisticsCalculator calculator = new StatisticsCalculator();
        StatisticsReporter reporter = new SimpleStatisticsReporter(System.out);

        try {
            ProcessingResult processingResult = processor.process(filePath);

            EventStatistics stats = calculator.calculate(processingResult);

            reporter.report(stats);

        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Could not process log file.");
            e.printStackTrace();
        }
    }
}
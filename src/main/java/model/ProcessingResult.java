package model;

import java.util.List;

/**
 * Holds the outcome of processing an entire log file.
 * Separates valid events from the count of invalid lines
 * so the statistics layer only ever sees clean data.
 */
public final class ProcessingResult {

    private final List<Event> validEvents;
    private final int invalidLineCount;

    public ProcessingResult(List<Event> validEvents, int invalidLineCount) {
        this.validEvents = List.copyOf(validEvents);
        this.invalidLineCount = invalidLineCount;
    }

    public List<Event> getValidEvents() {
        return validEvents;
    }

    public int getInvalidLineCount() {
        return invalidLineCount;
    }
}
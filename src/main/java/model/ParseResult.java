package model;

/**
 * Represents the outcome of parsing and validating a single line.
 */
public final class ParseResult {

    private final Event event;
    private final String errorReason;

    private ParseResult(Event event, String errorReason) {
        this.event = event;
        this.errorReason = errorReason;
    }

    public static ParseResult success(Event event) {
        return new ParseResult(event, null);
    }

    public static ParseResult failure(String reason) {
        return new ParseResult(null, reason);
    }

    public boolean isValid() {
        return event != null;
    }

    public Event getEvent() {
        return event;
    }

    public String getErrorReason() {
        return errorReason;
    }
}
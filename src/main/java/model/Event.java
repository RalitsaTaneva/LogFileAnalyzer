package model;

import java.time.Instant;

/**
 * Represents a fully validated event parsed from a log line.
 */
public final class Event {

    private final String eventId;
    private final String userId;
    private final Instant timestamp;
    private final EventAction action;

    // Action-specific optional fields
    private final String articleId;
    private final String target;
    private final Double amount;

    public Event(
        String eventId,
        String userId,
        Instant timestamp,
        EventAction action,
        String articleId,
        String target,
        Double amount
    ) {
        this.eventId = eventId;
        this.userId = userId;
        this.timestamp = timestamp;
        this.action = action;
        this.articleId = articleId;
        this.target = target;
        this.amount = amount;
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public EventAction getAction() {
        return action;
    }

    public String getArticleId() {
        return articleId;
    }

    public String getTarget() {
        return target;
    }

    public Double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return "Event{eventId='" + eventId + "', userId='" + userId +
            "', action=" + action + ", timestamp=" + timestamp + "}";
    }
}
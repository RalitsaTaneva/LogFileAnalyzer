package parser;

import model.EventAction;
import model.Event;
import model.ParseResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.Locale;

public class JsonEventParser implements EventParser {

    private static final Pattern UUID_PATTERN = Pattern.compile(
        "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    );

    private static final String FIELD_EVENT_ID = "eventId";
    private static final String FIELD_USER_ID = "userId";
    private static final String FIELD_TIMESTAMP = "timestamp";
    private static final String FIELD_ACTION = "action";
    private static final String FIELD_ARTICLE_ID = "articleId";
    private static final String FIELD_TARGET = "target";
    private static final String FIELD_AMOUNT = "amount";

    private static final String ERR_EMPTY_LINE = "Empty line";
    private static final String ERR_INVALID_JSON = "Invalid JSON";
    private static final String ERR_MISSING_FIELD = "Missing field: %s";
    private static final String ERR_INVALID_UUID = "Invalid UUID for %s: %s";
    private static final String ERR_INVALID_TIMESTAMP = "Invalid ISO-8601 timestamp: %s";
    private static final String ERR_UNKNOWN_ACTION = "Unknown action: %s";
    private static final String ERR_EMPTY_FIELD = "%s event field '%s' cannot be empty";
    private static final String ERR_NON_NUMERIC = "Purchase event has non-numeric amount: %s";
    private static final String ERR_NON_POSITIVE = "Purchase event has non-positive amount: %.2f";

    private final ObjectMapper objectMapper;

    public JsonEventParser() {
        this.objectMapper = new ObjectMapper();
    }

    public ParseResult parse(String line) {
        if (line == null || line.isBlank()) {
            return ParseResult.failure(ERR_EMPTY_LINE);
        }

        JsonNode node = parseJson(line);
        if (node == null) {
            return ParseResult.failure(ERR_INVALID_JSON);
        }

        Optional<String> error = validateBaseFields(node)
            .or(() -> {
                EventAction action = EventAction.fromString(node.get(FIELD_ACTION).asText());
                return validateActionFields(node, action);
            });

        if (error.isPresent()) {
            return ParseResult.failure(error.get());
        }

        return ParseResult.success(buildEvent(node));
    }

    private JsonNode parseJson(String line) {
        try {
            JsonNode node = objectMapper.readTree(line);
            return node.isObject() ? node : null;
        } catch (Exception e) {
            return null;
        }
    }

    private Optional<String> validateBaseFields(JsonNode node) {
        return validateEventId(node)
            .or(() -> validateUserId(node))
            .or(() -> validateTimestamp(node))
            .or(() -> validateAction(node));
    }

    private Optional<String> validateEventId(JsonNode node) {
        String eventId = getRequiredString(node, FIELD_EVENT_ID);
        if (eventId == null) return Optional.of(String.format(Locale.US, ERR_MISSING_FIELD, FIELD_EVENT_ID));
        if (!isValidUuid(eventId)) return Optional.of(String.format(Locale.US, ERR_INVALID_UUID, FIELD_EVENT_ID, eventId));
        return Optional.empty();
    }

    private Optional<String> validateUserId(JsonNode node) {
        String userId = getRequiredString(node, FIELD_USER_ID);
        if (userId == null) return Optional.of(String.format(Locale.US, ERR_MISSING_FIELD, FIELD_USER_ID));
        if (!isValidUuid(userId)) return Optional.of(String.format(Locale.US, ERR_INVALID_UUID, FIELD_USER_ID, userId));
        return Optional.empty();
    }

    private Optional<String> validateTimestamp(JsonNode node) {
        String timestamp = getRequiredString(node, FIELD_TIMESTAMP);
        if (timestamp == null) return Optional.of(String.format(Locale.US, ERR_MISSING_FIELD, FIELD_TIMESTAMP));
        try {
            Instant.parse(timestamp);
        } catch (DateTimeParseException e) {
            return Optional.of(String.format(Locale.US, ERR_INVALID_TIMESTAMP, timestamp));
        }
        return Optional.empty();
    }

    private Optional<String> validateAction(JsonNode node) {
        String action = getRequiredString(node, FIELD_ACTION);
        if (action == null) return Optional.of(String.format(Locale.US, ERR_MISSING_FIELD, FIELD_ACTION));
        if (EventAction.fromString(action) == null) return Optional.of(String.format(Locale.US, ERR_UNKNOWN_ACTION, action));
        return Optional.empty();
    }

    private Optional<String> validateActionFields(JsonNode node, EventAction action) {
        return switch (action) {
            case VIEW -> validateViewFields(node);
            case CLICK -> validateClickFields(node);
            case PURCHASE -> validatePurchaseFields(node);
            default -> Optional.empty();
        };
    }

    private Optional<String> validateViewFields(JsonNode node) {
        String articleId = getRequiredString(node, FIELD_ARTICLE_ID);
        if (articleId == null) return Optional.of(String.format(Locale.US, ERR_MISSING_FIELD, FIELD_ARTICLE_ID));
        if (articleId.isBlank()) return Optional.of(String.format(Locale.US, ERR_EMPTY_FIELD, "view", FIELD_ARTICLE_ID));
        return Optional.empty();
    }

    private Optional<String> validateClickFields(JsonNode node) {
        String target = getRequiredString(node, FIELD_TARGET);
        if (target == null) return Optional.of(String.format(Locale.US, ERR_MISSING_FIELD, FIELD_TARGET));
        if (target.isBlank()) return Optional.of(String.format(Locale.US, ERR_EMPTY_FIELD, "Click", FIELD_TARGET));
        return Optional.empty();
    }

    private Optional<String> validatePurchaseFields(JsonNode node) {
        JsonNode amountNode = node.get(FIELD_AMOUNT);
        if (amountNode == null || amountNode.isNull()) {
            return Optional.of(String.format(Locale.US, ERR_MISSING_FIELD, FIELD_AMOUNT));
        }
        if (!amountNode.isNumber()) {
            return Optional.of(String.format(Locale.US, ERR_NON_NUMERIC, amountNode.asText()));
        }
        double amount = amountNode.asDouble();
        if (amount <= 0) {
            return Optional.of(String.format(Locale.US, ERR_NON_POSITIVE, amount));
        }
        return Optional.empty();
    }

    private String getRequiredString(JsonNode node, String field) {
        JsonNode fieldNode = node.get(field);
        if (fieldNode == null || fieldNode.isNull()) return null;
        String value = fieldNode.asText().trim();
        return value.isEmpty() ? null : value;
    }

    private boolean isValidUuid(String value) {
        return value != null && UUID_PATTERN.matcher(value).matches();
    }

    private Event buildEvent(JsonNode node) {
        EventAction action = EventAction.fromString(node.get(FIELD_ACTION).asText());
        return new Event(
            node.get(FIELD_EVENT_ID).asText(),
            node.get(FIELD_USER_ID).asText(),
            Instant.parse(node.get(FIELD_TIMESTAMP).asText()),
            action,
            node.has(FIELD_ARTICLE_ID) ? node.get(FIELD_ARTICLE_ID).asText() : null,
            node.has(FIELD_TARGET) ? node.get(FIELD_TARGET).asText() : null,
            node.has(FIELD_AMOUNT) ? node.get(FIELD_AMOUNT).asDouble() : null
        );
    }
}
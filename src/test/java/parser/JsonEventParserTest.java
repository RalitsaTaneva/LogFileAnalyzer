package parser;

import model.ParseResult;
import model.EventAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonEventParserTest {

    private JsonEventParser parser;

    private static final String VALID_EVENT_ID  = "550e8400-e29b-41d4-a716-446655440000";
    private static final String VALID_USER_ID   = "c1b7d8f0-1c3a-4d95-8d0d-6df3f1d5b001";
    private static final String VALID_TIMESTAMP = "2026-05-01T10:00:00Z";

    @BeforeEach
    void setUp() {
        parser = new JsonEventParser();
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private String loginEvent() {
        return """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
    }

    private String withField(String action, String extraField) {
        return """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"%s",%s}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID, action, extraField).trim();
    }

    private String withoutField(String field) {
        return loginEvent().replace("""
            ,"%s":"%s"
            """.strip(), "").replace("""
            "%s":"%s",
            """.strip(), "");
    }

    // ─── null
    @Test
    void testNullLineReturnsFailure() {
        assertFalse(parser.parse(null).isValid());
    }

    @Test
    void testNullLineHasDescriptiveError() {
        assertTrue(parser.parse(null).getErrorReason().toLowerCase().contains("empty"));
    }

    @Test
    void testInvalidJsonReturnsFailure() {
        assertFalse(parser.parse("NOT_JSON").isValid());
    }

    @Test
    void testJsonArrayReturnsFailure() {
        assertFalse(parser.parse("[1,2,3]").isValid());
    }

    // ─── valid login ────────────────────────────────────────────────────────

    @Test
    void testValidLoginEventIsValid() {
        assertTrue(parser.parse(loginEvent()).isValid());
    }

    @Test
    void testValidLoginEventHasCorrectUserId() {
        assertEquals(VALID_USER_ID, parser.parse(loginEvent()).getEvent().getUserId());
    }

    @Test
    void testValidLoginEventHasCorrectEventId() {
        assertEquals(VALID_EVENT_ID, parser.parse(loginEvent()).getEvent().getEventId());
    }

    @Test
    void testValidLoginEventHasCorrectAction() {
        assertEquals(EventAction.LOGIN, parser.parse(loginEvent()).getEvent().getAction());
    }

    @Test
    void testValidLoginEventHasCorrectTimestamp() {
        assertNotNull(parser.parse(loginEvent()).getEvent().getTimestamp());
    }

    // ─── eventId ──────────────────────────────────────────────────────────────

    @Test
    void testMissingEventIdReturnsFailure() {
        String line = """
            {"timestamp":"%s","userId":"%s","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testMissingEventIdHasDescriptiveError() {
        String line = """
            {"timestamp":"%s","userId":"%s","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().contains("eventId"));
    }

    @Test
    void testInvalidEventIdUuidReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"NOT-A-UUID","userId":"%s","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testInvalidEventIdUuidHasDescriptiveError() {
        String line = """
            {"timestamp":"%s","eventId":"NOT-A-UUID","userId":"%s","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().contains("eventId"));
    }

    // ─── userId ───────────────────────────────────────────────────────────────

    @Test
    void testMissingUserIdReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testInvalidUserIdUuidReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"INVALID","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testInvalidUserIdUuidHasDescriptiveError() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"INVALID","action":"login"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().contains("userId"));
    }

    // ─── timestamp ────────────────────────────────────────────────────────────

    @Test
    void testMissingTimestampReturnsFailure() {
        String line = """
            {"eventId":"%s","userId":"%s","action":"login"}
            """.formatted(VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testInvalidTimestampFormatReturnsFailure() {
        String line = """
            {"timestamp":"not-a-date","eventId":"%s","userId":"%s","action":"login"}
            """.formatted(VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testInvalidTimestampFormatHasDescriptiveError() {
        String line = """
            {"timestamp":"not-a-date","eventId":"%s","userId":"%s","action":"login"}
            """.formatted(VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().toLowerCase().contains("timestamp"));
    }

    // ─── action ───────────────────────────────────────────────────────────────

    @Test
    void testMissingActionReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testUnknownActionReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"unknown"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testUnknownActionHasDescriptiveError() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"unknown"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().toLowerCase().contains("unknown"));
    }

    @Test
    void testActionIsCaseInsensitive() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"LOGIN"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).isValid());
    }

    // ─── view ─────────────────────────────────────────────────────────────────

    @Test
    void testValidViewEventIsValid() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"view","articleId":"art-1"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).isValid());
    }

    @Test
    void testViewEventWithoutArticleIdReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"view"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testViewEventWithoutArticleIdHasDescriptiveError() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"view"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().contains("articleId"));
    }

    @Test
    void testValidViewEventHasCorrectArticleId() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"view","articleId":"art-99"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertEquals("art-99", parser.parse(line).getEvent().getArticleId());
    }

    // ─── click ────────────────────────────────────────────────────────────────

    @Test
    void testValidClickEventIsValid() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"click","target":"btn"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).isValid());
    }

    @Test
    void testClickEventWithoutTargetReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"click"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testClickEventWithoutTargetHasDescriptiveError() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"click"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().contains("target"));
    }

    @Test
    void testValidClickEventHasCorrectTarget() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"click","target":"subscribe-btn"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertEquals("subscribe-btn", parser.parse(line).getEvent().getTarget());
    }

    // ─── purchase ─────────────────────────────────────────────────────────────

    @Test
    void testValidPurchaseEventIsValid() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"purchase","amount":19.99}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).isValid());
    }

    @Test
    void testPurchaseEventWithoutAmountReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"purchase"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testPurchaseEventWithStringAmountReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"purchase","amount":"invalid"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testPurchaseEventWithStringAmountHasDescriptiveError() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"purchase","amount":"invalid"}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertTrue(parser.parse(line).getErrorReason().toLowerCase().contains("amount"));
    }

    @Test
    void testPurchaseEventWithZeroAmountReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"purchase","amount":0}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testPurchaseEventWithNegativeAmountReturnsFailure() {
        String line = """
            {"timestamp":"%s","eventId":"%s","userId":"%s","action":"purchase","amount":-5.00}
            """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();
        assertFalse(parser.parse(line).isValid());
    }

    @Test
    void testValidPurchaseEventHasCorrectAmount() {
        String line = """
        {"timestamp":"%s","eventId":"%s","userId":"%s","action":"purchase","amount":42.50}
        """.formatted(VALID_TIMESTAMP, VALID_EVENT_ID, VALID_USER_ID).trim();

        assertEquals(42.50, parser.parse(line).getEvent().getAmount(), 0.0001);
    }
}
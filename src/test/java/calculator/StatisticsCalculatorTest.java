package calculator;

import model.Event;
import model.EventAction;
import model.EventStatistics;
import model.ProcessingResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatisticsCalculatorTest {

    private StatisticsCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new StatisticsCalculator();
    }

    @Test
    void shouldCalculateCorrectTotalValidEvents() {
        List<Event> events = List.of(createViewEvent("user1"), createViewEvent("user2"));
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals(2, stats.getTotalValidEvents());
    }

    @Test
    void shouldReturnCorrectInvalidLineCountFromProcessingResult() {
        ProcessingResult result = new ProcessingResult(Collections.emptyList(), 5);

        EventStatistics stats = calculator.calculate(result);

        assertEquals(5, stats.getTotalInvalidLines());
    }

    @Test
    void shouldCalculateCorrectTotalPurchaseAmount() {
        List<Event> events = List.of(
            createPurchaseEvent("user1", 10.50),
            createPurchaseEvent("user2", 20.00)
        );
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals(30.50, stats.getTotalPurchaseAmount(), 0.001);
    }

    @Test
    void shouldCalculateCorrectAveragePurchaseAmount() {
        List<Event> events = List.of(
            createPurchaseEvent("user1", 10.00),
            createPurchaseEvent("user2", 20.00)
        );
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals(15.00, stats.getAveragePurchaseAmount(), 0.001);
    }

    @Test
    void shouldIdentifyLargestPurchase() {
        List<Event> events = List.of(
            createPurchaseEvent("user1", 50.00),
            createPurchaseEvent("user2", 100.00)
        );
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals(100.00, stats.getLargestPurchase());
    }

    @Test
    void shouldIdentifyMostActiveUser() {
        List<Event> events = List.of(
            createViewEvent("user-A"),
            createViewEvent("user-B"),
            createViewEvent("user-B")
        );
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals("user-B", stats.getMostActiveUser());
    }

    @Test
    void shouldHandleTieBreakForMostActiveUserAlphabetically() {
        List<Event> events = List.of(
            createViewEvent("user-B"),
            createViewEvent("user-A")
        );
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals("user-A", stats.getMostActiveUser());
    }

    @Test
    void shouldLimitTopUsersToThree() {
        List<Event> events = List.of(
            createViewEvent("u1"), createViewEvent("u1"),
            createViewEvent("u2"), createViewEvent("u2"),
            createViewEvent("u3"),
            createViewEvent("u4")
        );
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals(3, stats.getTopActiveUsers().size());
    }

    @Test
    void shouldCountEventsPerActionCorrectly() {
        List<Event> events = List.of(
            createViewEvent("u1"),
            createPurchaseEvent("u1", 10.0)
        );
        ProcessingResult result = new ProcessingResult(events, 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals(1, stats.getEventCountPerAction().get("view"));
    }

    @Test
    void shouldReturnDefaultValueWhenNoEventsExist() {
        ProcessingResult result = new ProcessingResult(Collections.emptyList(), 0);

        EventStatistics stats = calculator.calculate(result);

        assertEquals("N/A", stats.getMostActiveUser());
    }

    // Помощни методи за лесно създаване на тестови данни
    private Event createViewEvent(String userId) {
        return new Event("id", userId, Instant.now(), EventAction.VIEW, "art1", null, null);
    }

    private Event createPurchaseEvent(String userId, double amount) {
        return new Event("id", userId, Instant.now(), EventAction.PURCHASE, null, null, amount);
    }
}
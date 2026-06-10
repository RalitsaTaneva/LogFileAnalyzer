package calculator;

import model.Event;
import model.EventAction;
import model.EventStatistics;
import model.ProcessingResult;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Computes all required statistics from a ProcessingResult.
 */
public class StatisticsCalculator {

    private static final int TOP_USERS_LIMIT = 3;
    private static final String DEFAULT_VALUE_NA = "N/A";

    public EventStatistics calculate(ProcessingResult result) {
        List<Event> events = result.getValidEvents();

        Map<String, Integer> countPerUser = calculateCountPerUser(events);
        Map<String, Integer> countPerAction = calculateCountPerAction(events);
        DoubleSummaryStatistics purchaseStats = calculatePurchaseStats(events);

        Map<String, Integer> topNMostActiveUsers = extractTopN(countPerUser, TOP_USERS_LIMIT);
        String mostActive = topNMostActiveUsers.keySet().stream().findFirst().orElse(DEFAULT_VALUE_NA);

        return new EventStatistics(
            events.size(),
            result.getInvalidLineCount(),
            countPerUser,
            countPerAction,
            purchaseStats.getSum(),
            purchaseStats.getAverage(),
            purchaseStats.getCount() > 0 ? purchaseStats.getMax() : 0.0,
            mostActive,
            topNMostActiveUsers
        );
    }

    private Map<String, Integer> calculateCountPerUser(List<Event> events) {
        Map<String, Integer> unsortedMap = events.stream()
            .collect(Collectors.groupingBy(
                Event::getUserId,
                Collectors.summingInt(e -> 1)
            ));

        return unsortedMap.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()))
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
            ));
    }

    private Map<String, Integer> calculateCountPerAction(List<Event> events) {
        return events.stream()
            .collect(Collectors.groupingBy(
                e -> e.getAction().name().toLowerCase(),
                Collectors.summingInt(e -> 1)
            ));
    }

    private DoubleSummaryStatistics calculatePurchaseStats(List<Event> events) {
        return events.stream()
            .filter(e -> e.getAction() == EventAction.PURCHASE)
            .mapToDouble(Event::getAmount)
            .summaryStatistics();
    }

    private Map<String, Integer> extractTopN(Map<String, Integer> sortedUsers, int n) {
        return sortedUsers.entrySet().stream()
            .limit(n)
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
            ));
    }
}
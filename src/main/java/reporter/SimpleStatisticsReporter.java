package reporter;

import model.EventStatistics;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Map;

public class SimpleStatisticsReporter implements StatisticsReporter {

    private final PrintStream out;

    private static final String SECTION_SUMMARY = "SUMMARY";
    private static final String SECTION_USERS = "EVENT COUNT PER USER";
    private static final String SECTION_PURCHASES = "PURCHASE STATISTICS";
    private static final String SECTION_MOST_ACTIVE = "MOST ACTIVE USER";
    private static final String SECTION_TOP_USERS = "TOP %d MOST ACTIVE USERS";
    private static final String SECTION_ACTIONS = "EVENT COUNT PER ACTION";

    private static final String MSG_NO_EVENTS = "  (no events recorded)";
    private static final String MSG_NO_USERS = "  (no users found)";
    private static final String MSG_NO_ACTIONS = "  (no actions recorded)";

    private static final String HEADER_TEMPLATE = "--- %s ---";
    private static final String USER_COUNT_TEMPLATE = "  %s: %d%n";
    private static final String PURCHASE_AMOUNT_TEMPLATE = "  Total purchase amount:   %.2f%n";
    private static final String AVG_PURCHASE_TEMPLATE = "  Average purchase amount: %.2f%n";
    private static final String LARGE_PURCHASE_TEMPLATE = "  Largest purchase:        %.2f%n";
    private static final String RANK_USER_TEMPLATE = "  %d. %s - %d events%n";
    private static final String ACTION_COUNT_TEMPLATE = "  %-10s %d%n";
    private static final String SUMMARY_VALID_TEMPLATE = "Total valid events:   %d";
    private static final String SUMMARY_INVALID_TEMPLATE = "Total invalid lines:  %d";

    public SimpleStatisticsReporter() {
        this(System.out);
    }

    public SimpleStatisticsReporter(PrintStream out) {
        this.out = out;
    }

    @Override
    public void report(EventStatistics stats) {
        printSummary(stats);
        printUserStatistics(stats);
        printPurchaseStatistics(stats);
        printMostActiveUser(stats);
        printTopActiveUsers(stats);
        printActionStatistics(stats);
        out.println();
    }

    private void printSummary(EventStatistics stats) {
        printSectionHeader(SECTION_SUMMARY);
        out.println(SUMMARY_VALID_TEMPLATE.formatted(stats.getTotalValidEvents()));
        out.println(SUMMARY_INVALID_TEMPLATE.formatted(stats.getTotalInvalidLines()));
    }

    private void printUserStatistics(EventStatistics stats) {
        printSectionHeader(SECTION_USERS);
        if (stats.getEventCountPerUser().isEmpty()) {
            out.println(MSG_NO_EVENTS);
        } else {
            stats.getEventCountPerUser().forEach((userId, count) ->
                out.printf(USER_COUNT_TEMPLATE, userId, count));
        }
    }

    private void printPurchaseStatistics(EventStatistics stats) {
        printSectionHeader(SECTION_PURCHASES);
        out.format(Locale.US, PURCHASE_AMOUNT_TEMPLATE, stats.getTotalPurchaseAmount());
        out.format(Locale.US, AVG_PURCHASE_TEMPLATE, stats.getAveragePurchaseAmount());
        out.format(Locale.US, LARGE_PURCHASE_TEMPLATE, stats.getLargestPurchase());
    }

    private void printTopActiveUsers(EventStatistics stats) {
        Map<String, Integer> topUsers = stats.getTopActiveUsers();
        printSectionHeader(SECTION_TOP_USERS.formatted(topUsers.size()));

        if (topUsers.isEmpty()) {
            out.println(MSG_NO_USERS);
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : topUsers.entrySet()) {
                out.printf(RANK_USER_TEMPLATE, rank++, entry.getKey(), entry.getValue());
            }
        }
    }

    private void printMostActiveUser(EventStatistics stats) {
        printSectionHeader(SECTION_MOST_ACTIVE);
        String topUser = stats.getMostActiveUser();
        if (topUser == null || topUser.isEmpty()) {
            out.println("  User: " + MSG_NO_EVENTS.trim());
        } else {
            out.println("  User: " + topUser);
        }
    }

    private void printActionStatistics(EventStatistics stats) {
        printSectionHeader(SECTION_ACTIONS);
        if (stats.getEventCountPerAction().isEmpty()) {
            out.println(MSG_NO_ACTIONS);
        } else {
            stats.getEventCountPerAction().forEach((action, count) ->
                out.printf(ACTION_COUNT_TEMPLATE, action + ":", count));
        }
    }

    private void printSectionHeader(String title) {
        out.println();
        out.printf((HEADER_TEMPLATE) + "%n", title);
    }
}

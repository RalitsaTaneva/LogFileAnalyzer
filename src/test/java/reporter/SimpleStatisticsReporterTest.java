package reporter;

import model.EventStatistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SimpleStatisticsReporterTest {

    private ByteArrayOutputStream outputStream;
    private SimpleStatisticsReporter reporter;
    private EventStatistics mockStats;

    @BeforeEach
    void setUp() {

        outputStream = new ByteArrayOutputStream();
        reporter = new SimpleStatisticsReporter(new PrintStream(outputStream));
        mockStats = mock(EventStatistics.class);

        when(mockStats.getEventCountPerUser()).thenReturn(Collections.emptyMap());
        when(mockStats.getTopActiveUsers()).thenReturn(Collections.emptyMap());
        when(mockStats.getEventCountPerAction()).thenReturn(Collections.emptyMap());
    }

    @Test
    void testReportContainsSummarySectionHeader() {
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("--- SUMMARY ---"));
    }

    @Test
    void testReportDisplaysTotalValidEvents() {
        when(mockStats.getTotalValidEvents()).thenReturn(100);
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("Total valid events:   100"));
    }

    @Test
    void testReportDisplaysTotalInvalidLines() {
        when(mockStats.getTotalInvalidLines()).thenReturn(5);
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("Total invalid lines:  5"));
    }

    @Test
    void testReportContainsPurchaseStatisticsHeader() {
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("--- PURCHASE STATISTICS ---"));
    }

    @Test
    void testReportFormatsTotalPurchaseAmountWithTwoDecimals() {
        when(mockStats.getTotalPurchaseAmount()).thenReturn(1234.567);

        reporter.report(mockStats);

        String output = outputStream.toString();

        assertTrue(output.contains("Total purchase amount:"));
        assertTrue(output.contains("1234.57"));
    }

    @Test
    void testReportFormatsAveragePurchaseAmountWithTwoDecimals() {
        when(mockStats.getAveragePurchaseAmount()).thenReturn(99.0);
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("Average purchase amount: 99.00"));
    }

    @Test
    void testReportDisplaysNoEventsMessageWhenUsersAreMissing() {
        when(mockStats.getEventCountPerUser()).thenReturn(Collections.emptyMap());
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("(no events recorded)"));
    }

    @Test
    void testReportContainsTopUsersHeaderWithDynamicCount() {
        Map<String, Integer> topUsers = Map.of("user1", 1, "user2", 2);
        when(mockStats.getTopActiveUsers()).thenReturn(topUsers);

        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("--- TOP 2 MOST ACTIVE USERS ---"));
    }

    @Test
    void testReportDisplaysTopUsersInRankOrder() {
        Map<String, Integer> topUsers = new LinkedHashMap<>();
        topUsers.put("alpha", 50);
        topUsers.put("beta", 30);
        when(mockStats.getTopActiveUsers()).thenReturn(topUsers);

        reporter.report(mockStats);
        String output = outputStream.toString();

        assertTrue(output.contains("1. alpha - 50 events"));
    }

    @Test
    void testReportContainsMostActiveUserSection() {
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("--- MOST ACTIVE USER ---"));
    }

    @Test
    void testReportDisplaysSpecificMostActiveUserName() {
        when(mockStats.getMostActiveUser()).thenReturn("SuperUser");
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("User: SuperUser"));
    }

    @Test
    void testReportContainsEventActionHeader() {
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("--- EVENT COUNT PER ACTION ---"));
    }

    @Test
    void testReportDisplaysNoActionsMessageWhenActionMapIsEmpty() {
        when(mockStats.getEventCountPerAction()).thenReturn(Collections.emptyMap());
        reporter.report(mockStats);
        assertTrue(outputStream.toString().contains("(no actions recorded)"));
    }
}
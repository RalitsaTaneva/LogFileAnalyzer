package model;

import java.util.Map;

/**
 * Holds all aggregated statistics derived from valid events.
 */
public final class EventStatistics {

    private final int totalValidEvents;
    private final int totalInvalidLines;
    private final Map<String, Integer> eventCountPerUser;    // userId -> count
    private final Map<String, Integer> eventCountPerAction; // action -> count
    private final double totalPurchaseAmount;
    private final double averagePurchaseAmount;
    private final double largestPurchase;
    private final String mostActiveUser;
    private final Map<String, Integer> topActiveUsers;

    public EventStatistics(
        int totalValidEvents,
        int totalInvalidLines,
        Map<String, Integer> eventCountPerUser,
        Map<String, Integer> eventCountPerAction,
        double totalPurchaseAmount,
        double averagePurchaseAmount,
        double largestPurchase,
        String mostActiveUser,
        Map<String, Integer> topActiveUsers
    ) {
        this.totalValidEvents = totalValidEvents;
        this.totalInvalidLines = totalInvalidLines;
        this.eventCountPerUser = Map.copyOf(eventCountPerUser);
        this.eventCountPerAction = Map.copyOf(eventCountPerAction);
        this.totalPurchaseAmount = totalPurchaseAmount;
        this.averagePurchaseAmount = averagePurchaseAmount;
        this.largestPurchase = largestPurchase;
        this.mostActiveUser = mostActiveUser;
        this.topActiveUsers = Map.copyOf(topActiveUsers);
    }

    public int getTotalValidEvents() {
        return totalValidEvents;
    }

    public int getTotalInvalidLines() {
        return totalInvalidLines;
    }

    public Map<String, Integer> getEventCountPerUser() {
        return eventCountPerUser;
    }

    public Map<String, Integer> getEventCountPerAction() {
        return eventCountPerAction;
    }

    public double getTotalPurchaseAmount() {
        return totalPurchaseAmount;
    }

    public double getAveragePurchaseAmount() {
        return averagePurchaseAmount;
    }

    public double getLargestPurchase() {
        return largestPurchase;
    }

    public String getMostActiveUser() {
        return mostActiveUser;
    }

    public Map<String, Integer> getTopActiveUsers() {
        return topActiveUsers;
    }
}
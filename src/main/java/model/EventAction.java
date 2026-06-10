package model;

public enum EventAction {
    LOGIN,
    LOGOUT,
    VIEW,
    CLICK,
    PURCHASE;

    public static EventAction fromString(String value) {
        if (value == null) {
            return null;
        }

        try {
            return EventAction.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
package model;

/** The life cycle of a booking: Waiting -> In Progress -> Completed. Cancelled is allowed before completion. */
public enum BookingStatus {
    WAITING("Waiting"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    BookingStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static BookingStatus fromLabel(String text) {
        for (BookingStatus status : values()) {
            if (status.label.equalsIgnoreCase(text) || status.name().equalsIgnoreCase(text)) {
                return status;
            }
        }
        return WAITING;
    }
}

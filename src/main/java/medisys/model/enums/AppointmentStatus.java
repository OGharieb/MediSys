package medisys.model.enums;

public enum AppointmentStatus {
    BOOKED,
    CHECKED_IN,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

    public boolean canTransitionTo(AppointmentStatus next) {
        if (next == null || this == next) {
            return false;
        }
        return switch (this) {
            case BOOKED -> next == CHECKED_IN || next == CANCELLED || next == NO_SHOW;
            case CHECKED_IN -> next == IN_PROGRESS || next == CANCELLED || next == NO_SHOW;
            case IN_PROGRESS -> next == COMPLETED;
            case COMPLETED, CANCELLED, NO_SHOW -> false; // Terminal states
        };
    }
}

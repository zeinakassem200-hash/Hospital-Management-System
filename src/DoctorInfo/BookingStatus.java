package DoctorInfo;

import PatientHistory.AppointmentStatus;

public enum BookingStatus {
    BOOKED,
    CHECKEDIN,
    INPROGRESS,
    COMPLETED,
    CANCELED,
    NOSHOW;
    public static BookingStatus fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return BookingStatus.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    @Override
    public String toString() {
        return switch (this) {
            case BOOKED -> "booked";
            case CHECKEDIN -> "checked in";
            case INPROGRESS -> "In progress";
            case COMPLETED -> "completed";
            case CANCELED -> "canceled";
            case NOSHOW -> "No show";
        };
    }

    
}

package PatientHistory;

public enum AppointmentStatus {
    FOLLOWUP,
    CONSULTATION,
    CHECKUP;

    public static AppointmentStatus fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return AppointmentStatus.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}


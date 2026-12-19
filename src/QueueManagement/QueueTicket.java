package QueueManagement;

import java.time.LocalDateTime;

/** Patient queue token and current waiting status. */
public final class QueueTicket {
    private final String token, doctorId, appointmentId, patientId, patientName;
    private final int priority; private final LocalDateTime checkedInAt;
    private QueueStatus status; private LocalDateTime calledAt;
    QueueTicket(String token, String doctorId, String appointmentId, String patientId, String patientName, int priority, LocalDateTime checkedInAt, QueueStatus status, LocalDateTime calledAt) {
        this.token = token; this.doctorId = doctorId; this.appointmentId = appointmentId; this.patientId = patientId; this.patientName = patientName;
        this.priority = priority; this.checkedInAt = checkedInAt; this.status = status; this.calledAt = calledAt;
    }
    public String getToken() { return token; } public String getDoctorId() { return doctorId; }
    public String getAppointmentId() { return appointmentId; } public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; } public int getPriority() { return priority; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; } public QueueStatus getStatus() { return status; }
    public LocalDateTime getCalledAt() { return calledAt; }
    void setStatus(QueueStatus status) { this.status = status; } void setCalledAt(LocalDateTime time) { calledAt = time; }
}

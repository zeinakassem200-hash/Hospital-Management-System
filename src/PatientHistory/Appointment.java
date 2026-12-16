package PatientHistory;
import java.util.Objects;
import java.util.UUID;


public class Appointment implements Comparable<Appointment> {
  

    private AppointmentStatus status;
    private Date date;
    private String id;
    private Doctor doctor;

    Appointment(AppointmentStatus status, String date, Doctor doctor) {
        this.status = status;
        this.date = date != null ? new Date(date) : null;
        this.doctor = doctor;
        this.id = UUID.randomUUID().toString();
    }
     Appointment(String id,AppointmentStatus status, String date, Doctor doctor) {
        this.id=id;
        this.status = status;
        this.date = date != null ? new Date(date) : null;
        this.doctor = doctor;
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public String getDate() {
        return date != null ? date.getDate() : "";
    }

    public String getStatus() {
        return status != null ? status.name() : "";
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public boolean setDoctor(Doctor doctor) {
        this.doctor = doctor;
        return true;
    }

    public boolean setStatus(String status) {
        this.status = AppointmentStatus.fromString(status);
        return true;
    }

    public boolean setDate(String date) {
        this.date = date != null ? new Date(date) : null;
        return true;
    }

    @Override
    public int compareTo(Appointment other) {
        if (other == null) {
            return 1;
        }
        int dateComparison;
        if (this.date == null && other.date == null) {
            dateComparison = 0;
        } else if (this.date == null) {
            dateComparison = 1;
        } else if (other.date == null) {
            dateComparison = -1;
        } else {
            dateComparison = other.date.compareTo(this.date);
        }

        if (dateComparison != 0) {
            return dateComparison;
        }

        return Integer.compare(Integer.parseInt(other.id), Integer.parseInt(this.id));
    }
}
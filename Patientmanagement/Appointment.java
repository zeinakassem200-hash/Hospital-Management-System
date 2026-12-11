import java.time.LocalDate;
import java.util.Objects;
enum AppointmentStatus {             
    FOLLOWUP,
    CONSULTATION,
    CHECKUP
}
class Appointment implements Comparable<Appointment> {
    private AppointmentStatus status ; 
    private Date date;
    static string ID;
    Doctor doctor;

    Appointment(AppointmentStatus status,String date,Doctor doctor){
      this.status=status; 
      date=new Date(date);
      this.doctor=doctor;
    }
    @Override
    public int compareTo(Appointment other) {
        int byDate = Objects.compare(this.date, other.date, LocalDate::compareTo);
        if (byDate != 0) {
            return byDate;
        }
        
        return Objects.compare(this.appointmentId, other.appointmentId, String::compareTo);
    }
}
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
    private String ID;
    static int counter;
    Doctor doctor;

    Appointment(AppointmentStatus status,String date,Doctor doctor){
      this.status=status; 
      this.date=new Date(date);
      this.doctor=doctor;
      counter+=1;
      this.ID=Integer.toString(counter);
    }
    @Override
 public int compareTo(Appointment other) {
        int dateComparison = other.date.compareTo(this.date);
        if (dateComparison != 0) {
            return dateComparison;
        }

        return Integer.compare(Integer.parseInt(other.ID),(Integer.parseInt(this.ID));
    }
}
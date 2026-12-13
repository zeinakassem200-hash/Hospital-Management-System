import java.time.LocalDate;
import java.util.Objects;
enum AppointmentStatus {             
    FOLLOWUP,
    CONSULTATION,
    CHECKUP,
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
class Appointment implements Comparable<Appointment> {
    private AppointmentStatus status ; 
    private Date date;
    private String Id;
    static int counter;
    Doctor doctor;

    Appointment(AppointmentStatus status,String date,Doctor doctor){
      this.status=status; 
      this.date=new Date(date);
      this.doctor=doctor;
      counter+=1;
      this.Id=Integer.toString(counter);
    }
    public String getId(){
     return Id;
    }
    Public String getDate(){
        return date.getDate();
    }
    public String getStatus(){
        return status.toString();
    }
    public Doctor getDoctor(){
        return doctor;
    }
    public boolean setDoctor(Doctor d){
       doctor=d;
       return true;
    }
    public boolean setStatus(String d){
        status=AppointmentStatus.fromString(d);
        return true;
    }
    public boolean setDate(String d){
        date=new Date(d);
    }
    @Override
 public int compareTo(Appointment other) {
        int dateComparison = other.date.compareTo(this.date);
        if (dateComparison != 0) {
            return dateComparison;
        }

        return Integer.compare(Integer.parseInt(other.Id),Integer.parseInt(this.Id));
    }
}
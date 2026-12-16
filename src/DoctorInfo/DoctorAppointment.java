package DoctorInfo;

import java.util.UUID;

import PatientHistory.*;

public class DoctorAppointment implements Comparable<DoctorAppointment> {
     private String Id;
     private Date d;
     private BookingStatus s;
     private Patient p;
     public DoctorAppointment(String date,String time,BookingStatus s,Patient p){
        this.d=new Date(date,time);
        this.s=s;
        this.p=p;
        this.Id= UUID.randomUUID().toString();
     }
  public DoctorAppointment(String id, Date d, BookingStatus s, Patient p) {
    this.Id = id;
    this.d = d;
    this.s = s;
    this.p = p;
  }
  public Patient getPatient(){
    return p;
  }
   public String getDate(){
    return d.getDate();
  }
  public String getTime(){
    return d.getTime();
  }
  public String getAppointmentStatus(){
    return s.toString();

  }
   public boolean setPatient(Patient p){
    if (p==null){
        throw new  illegalPatientException("Invalid Patient");    //custom made exception
      return false ;} 
    this.p=p;                       
    return true;
  }
  public boolean setStatus(BookingStatus s){
      if (s==null)
        return false; 
    this.s=s;
    return true;
  }
  public String getStatus(){
    return s.toString();
  }
  public boolean setDate(String date,String time){
    Date d=new Date(date,time);
    this.d=d;
    return true;
  }
  public String getId(){
    return Id;
  }
  @Override 
  public int compareTo(DoctorAppointment other) {
   if (other.d!=null && this.d!=null){
    int i=other.d.compareTo(this.d); 
    return i;
    
  }


  } 
}

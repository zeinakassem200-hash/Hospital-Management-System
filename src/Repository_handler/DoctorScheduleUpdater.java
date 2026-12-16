package Repository_handler;

import java.util.Map;
import java.util.TreeSet;

import DoctorInfo.BookingStatus;
import DoctorInfo.DoctorAppointment;
import java.util.HashMap;
import javax.management.InvalidAttributeValueException;
                                               //updater for a  specific appointment for specific doctor
public class DoctorScheduleUpdater {
    private DoctorAppointment appt; 

    public DoctorScheduleUpdater() {
        
    }
    public boolean setAppointment(DoctorAppointment appt){
        if (appt==null)
            return false;
        this.appt=appt;
        return true;
    }
     public boolean updateDate(String date,String time) {
        if (date == null || date.isBlank() || time == null || time.isBlank() ) {
            return false;
        }
        appt.setDate(date,time);
        return true;
    }
    public boolean updateStatus(BookingStatus s){
        if (s==null)
            return false; 
        appt.setStatus(s);
        return true;
    }
   public boolean updatePatient(Patient p) {
    if (p==null)
        return false; 
    appt.setPatient(p);
    return true;
   } 
}

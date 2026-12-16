package Repository_handler;
import PatientHistory.*;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.function.Consumer;

import DoctorInfo.DoctorAppointment;



public class AppointmentUpdater {
    private final Map<String, History> records;
    public AppointmentUpdater(Map<String, History> records) {
        this.records = Objects.requireNonNull(records, "records must not be null");
    }

    private boolean updateAppointment(String patientId, String apptId, Consumer<Appointment> updater) {
        if (patientId == null || apptId == null) {
            return false;
        }
        History history = records.get(patientId);
        if (history == null) {
            return false;
        }
        Appointment appointment = history.getAppointmentById(apptId);
        if (appointment == null) {
            return false;
        }
        updater.accept(appointment);
        return true;
    }

    public boolean updateDoctor(String patientId, Doctor doctor, String apptId) {
        if (doctor == null) {
            return false;
        }
        return updateAppointment(patientId, apptId, appt -> appt.setDoctor(doctor));
    }

    public boolean updateDate(String patientId, String date, String apptId) {
        if (date == null || date.isBlank()) {
            return false;
        }
        return updateAppointment(patientId, apptId, appt -> appt.setDate(date.trim()));
    }

    public boolean updateStatus(String patientId, AppointmentStatus status, String apptId) {
        if (status == null) {
            return false;
        }
   
        return updateAppointment(patientId, apptId, appt -> appt.setStatus(status.name()));
    }
}
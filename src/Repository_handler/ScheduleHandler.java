package Repository_handler;

import DoctorInfo.*;
import PatientHistory.Date;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeSet;

public class ScheduleHandler {
    private static ScheduleHandler instance;
    private final Map<String, TreeSet<DoctorAppointment>> schedule;
    private final Path filePath;
    private final ObjectMapper mapper;
    private final DoctorScheduleUpdater updater;
    private boolean dirty = false;

    private ScheduleHandler(String s) {
        this.filePath = Path.of(s);
        this.schedule = new HashMap<>();
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        this.updater = new DoctorScheduleUpdater();
    }

    public static synchronized ScheduleHandler createInstance(String fileName) {
        if (instance == null) {
            instance = new ScheduleHandler(fileName);
        }
        return instance;
    }

    public void loadSchedulesFromJson() throws IOException {
        if (!Files.exists(filePath)) {
            schedule.clear();
            dirty = false;
            return;
        }

        JsonNode root = mapper.readTree(filePath.toFile());
        schedule.clear();

        Iterator> doctorEntries = root.fields();
        PatientInfoFile patientFile = PatientInfoFile.getInstance();

        while (doctorEntries.hasNext()) {
            Map.Entry<String, JsonNode> entry = doctorEntries.next();
            String doctorId = entry.getKey();
            JsonNode appointmentsNode = entry.getValue()
                    .path("Schedule")
                    .path("Appointments");

            TreeSet<DoctorAppointment> appointments = new TreeSet<>();
            if (appointmentsNode.isArray()) {
                for (JsonNode apptNode : appointmentsNode) {
                    String id = apptNode.path("Id").asText();
                    String dateStr = apptNode.path("Date").asText();
                    String timeStr = apptNode.path("Time").asText();
                    String statusStr = apptNode.path("status").asText();
                    Date dateObj = new Date(dateStr, timeStr);
                    BookingStatus status = BookingStatus.fromString(statusStr);
                    String patientId = apptNode.path("PatientId").asText("");
                    Patient patient = patientId.isBlank() ? null : patientFile.searchPatientById(patientId);
                    DoctorAppointment appt = new DoctorAppointment(id, dateObj, status, patient);
                    appointments.add(appt);
                }
            }

            schedule.put(doctorId, appointments);
        }

        dirty = false;
    }

    public void saveSchedulesToJson() throws IOException {
        ObjectNode root = mapper.createObjectNode();

        for (Map.Entry<String, TreeSet<DoctorAppointment>> entry : schedule.entrySet()) {
            String doctorId = entry.getKey();
            TreeSet<DoctorAppointment> appointments = entry.getValue();

            ObjectNode doctorNode = mapper.createObjectNode();
            ObjectNode scheduleNode = mapper.createObjectNode();
            ArrayNode appointmentsArray = mapper.createArrayNode();

            if (appointments != null) {
                for (DoctorAppointment appt : appointments) {
                    ObjectNode apptNode = mapper.createObjectNode();
                    String apptDate = appt.getDate();
                    String time=appt.getTime();
                    Patient patient = appt.getPatient();

                    apptNode.put("Id", appt.getId() != null ? appt.getId() : "");
                    apptNode.put("Date", apptDate != null? apptDate : "");
                    apptNode.put("Time", time != null  ? time : "");
                    apptNode.put("status", appt.getStatus() != null ? appt.getStatus() : "");
                    apptNode.put("PatientId", patient != null && patient.getId() != null ? patient.getId() : "");

                    appointmentsArray.add(apptNode);
                }
            }

            scheduleNode.set("Appointments", appointmentsArray);
            doctorNode.set("Schedule", scheduleNode);
            root.set(doctorId, doctorNode);
        }

        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        mapper.writeValue(filePath.toFile(), root);
        dirty = false;
    }

   

    public boolean addAppointment(DoctorAppointment appt, String doctorId) {
        if (doctorId == null || doctorId.isBlank() || appt == null) {
            return false;
        }
        TreeSet<DoctorAppointment> appointments = schedule.computeIfAbsent(doctorId, k -> new TreeSet<>());
        boolean added = appointments.add(appt);
        if (added) {
            dirty = true;
        }
        return added;
    }

    public boolean deleteAppointment(DoctorAppointment appt, String doctorId) {
        if (doctorId == null || doctorId.isBlank() || appt == null) {
            return false;
        }
        TreeSet<DoctorAppointment> appointments = schedule.get(doctorId);
        if (appointments == null) {
            return false;
        }
        boolean removed = appointments.remove(appt);
        if (removed) {
            dirty = true;
        }
        return removed;
    }

    public boolean deleteAppointmentById(String doctorId, String appointmentId) {
        if (doctorId == null || doctorId.isBlank() || appointmentId == null || appointmentId.isBlank()) {
            return false;
        }
        TreeSet<DoctorAppointment> appointments = schedule.get(doctorId);
        if (appointments == null) {
            return false;
        }
        boolean removed = appointments.removeIf(appt -> appointmentId.equals(appt.getId()));
        if (removed) {
            dirty = true;
        }
        return removed;
    }

    public boolean updateAppointmentDate(DoctorAppointment appt, String time, String date) {
        if (appt == null) {
            return false;
        }
        this.updater.setAppointment(appt);
        if (this.updater.updateDate(date, time)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean updateAppointmentStatus(DoctorAppointment appt, BookingStatus s) {
        if (appt == null) {
            return false;
        }
        this.updater.setAppointment(appt);
        if (this.updater.updateStatus(s)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean updateAppointmentPatient(DoctorAppointment appt, Patient p) {
        if (appt == null) {
            return false;
        }
        this.updater.setAppointment(appt);
        if (this.updater.updatePatient(p)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    

    public void saveAll() throws IOException {
        if (dirty || !Files.exists(filePath)) {
            saveSchedulesToJson();
        }
    }

    public void reloadSchedulesFromJson() throws IOException {
        loadSchedulesFromJson();
    }

    public boolean hasUnsavedChanges() {
        return dirty;
    }

    public boolean scheduleFileExists() {
        return Files.exists(filePath);
    }

    public boolean deleteScheduleFile() throws IOException {
        boolean deleted = Files.deleteIfExists(filePath);
        if (deleted) {
            schedule.clear();
            dirty = false;
        }
        return deleted;
    }

    public Path getFilePath() {
        return filePath;
    }

    public Map<String, TreeSet<DoctorAppointment>> getSchedule() {
        return schedule;
    }
}
package Repository_handler;

import PatientHistory.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

class PatientHistoryFile {
    private static PatientHistoryFile patientHistoryInstance;

    private final VitalsUpdater vitalsUpdater;
    private final AppointmentUpdater appointmentUpdater;
    private final String file;
    private final Map<String, History> records;
    private final ObjectMapper mapper;
    private boolean dirty;

    private PatientHistoryFile(String file) {
        this.file = file;
        this.records = new LinkedHashMap<>();
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        this.vitalsUpdater = new VitalsUpdater(this.records);
        this.appointmentUpdater = new AppointmentUpdater(this.records);
    }

    public static void createInstance() {
        if (patientHistoryInstance == null) {
            patientHistoryInstance = new PatientHistoryFile("patientshistory.json");
        }
    }

    public static PatientHistoryFile getInstance() {
        if (patientHistoryInstance == null) {
            createInstance();
        }
        return patientHistoryInstance;
    }

    public Map<String, History> getRecords() {
        return records;
    }

    public boolean isDirty() {
        return dirty;
    }

    // --- Add & Remove Patient Records ---

    public boolean addPatient(String patientId) {
        if (patientId == null || patientId.isBlank() || records.containsKey(patientId)) {
            return false;
        }
        records.put(patientId, new History());
        this.dirty = true;
        return true;
    }

    public boolean removePatient(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return false;
        }
        if (records.remove(patientId) != null) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean hasPatient(String patientId) {
        return patientId != null && records.containsKey(patientId);
    }

    public History getHistory(String patientId) {
        return patientId != null ? records.get(patientId) : null;
    }

    

    public void updateDiagnosis(String patientId, String newDiagnosis) {
        History h = records.get(patientId);
        if (h != null) {
            h.setDiagnosis(newDiagnosis);
            this.dirty = true;
        }
    }

    public void appendDiagnosis(String patientId, String extraText) {
        History h = records.get(patientId);
        if (h != null && extraText != null && !extraText.isBlank()) {
            String current = h.getDiagnosis() != null ? h.getDiagnosis() : "";
            String updated = current.isBlank() ? extraText.trim() : current + "; " + extraText.trim();
            h.setDiagnosis(updated);
            this.dirty = true;
        }
    }

    public void updateNote(String patientId, String newNote) {
        History h = records.get(patientId);
        if (h != null) {
            h.setNote(newNote);
            this.dirty = true;
        }
    }

    public void appendNote(String patientId, String extraText) {
        History h = records.get(patientId);
        if (h != null && extraText != null && !extraText.isBlank()) {
            String current = h.getNote() != null ? h.getNote() : "";
            String updated = current.isBlank() ? extraText.trim() : current + "; " + extraText.trim();
            h.setNote(updated);
            this.dirty = true;
        }
    }

    public void setAllergies(String patientId, String[] allergies) {
        History h = records.get(patientId);
        if (h != null) {
            h.setAllergies(allergies);
            this.dirty = true;
        }
    }

    public void addAllergies(String patientId, String[] allergies) {
        History h = records.get(patientId);
        if (h != null) {
            h.addAllergies(allergies);
            this.dirty = true;
        }
    }

    

    public boolean updateVitals(String patientId, Integer hr, Float temp, String bp, Float oxygenPercentage) {
        boolean anyUpdated = false;
        if (hr != null && vitalsUpdater.updateHeartRate(patientId, hr)) {
            anyUpdated = true;
        }
        if (temp != null && vitalsUpdater.updateTemperature(patientId, temp)) {
            anyUpdated = true;
        }
        if (bp != null && vitalsUpdater.updateBloodPressure(patientId, bp)) {
            anyUpdated = true;
        }
        if (oxygenPercentage != null && vitalsUpdater.updateOxygenPercentage(patientId, oxygenPercentage)) {
            anyUpdated = true;
        }
        if (anyUpdated) {
            this.dirty = true;
        }
        return anyUpdated;
    }

    public boolean updateHeartRate(String patientId, Integer hr) {
        if (vitalsUpdater.updateHeartRate(patientId, hr)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean updateTemperature(String patientId, Float temp) {
        if (vitalsUpdater.updateTemperature(patientId, temp)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean updateBloodPressure(String patientId, String bp) {
        if (vitalsUpdater.updateBloodPressure(patientId, bp)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean updateOxygenPercentage(String patientId, Float oxygenPercentage) {
        if (vitalsUpdater.updateOxygenPercentage(patientId, oxygenPercentage)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    // --- Appointments ---

    public boolean addAppointment(String patientId, Appointment appt) {
        if (patientId == null || patientId.isBlank() || appt == null) {
            return false;
        }
        History h = records.get(patientId);
        if (h == null) {
            return false;
        }
        TreeSet<Appointment> appts = h.getAppointments();
        if (appts == null) {
            appts = new TreeSet<>();
            h.setAppointments(appts);
        }
        boolean added = appts.add(appt);
        if (added) {
            this.dirty = true;
        }
        return added;
    }

    public boolean removeAppointment(String patientId, String apptId) {
        if (patientId == null || apptId == null) {
            return false;
        }
        History h = records.get(patientId);
        if (h == null || h.getAppointments() == null) {
            return false;
        }
        boolean removed = h.getAppointments().removeIf(a -> apptId.equals(a.getId()));
        if (removed) {
            this.dirty = true;
        }
        return removed;
    }

    public boolean updateAppointmentDoctor(String patientId, Doctor doctor, String apptId) {
        if (appointmentUpdater.updateDoctor(patientId, doctor, apptId)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean updateAppointmentDate(String patientId, String date, String apptId) {
        if (appointmentUpdater.updateDate(patientId, date, apptId)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    public boolean updateAppointmentStatus(String patientId, AppointmentStatus status, String apptId) {
        if (appointmentUpdater.updateStatus(patientId, status, apptId)) {
            this.dirty = true;
            return true;
        }
        return false;
    }

    

    public void saveIfDirty() throws IOException {
        if (this.dirty) {
            saveToFile();
        }
    }

    public void reloadFromFile() throws IOException {
        parsePatientFile();
    }

    public boolean fileExists() {
        return Files.exists(Path.of(this.file));
    }

    public boolean deleteFile() throws IOException {
        boolean deleted = Files.deleteIfExists(Path.of(this.file));
        if (deleted) {
            records.clear();
            this.dirty = false;
        }
        return deleted;
    }

    public void parsePatientFile() throws IOException {
        Path path = Path.of(this.file);
        if (!Files.exists(path)) {
            records.clear();
            this.dirty = false;
            return;
        }

        JsonNode root = mapper.readTree(path.toFile());
        records.clear();

        Iterator> fields = root.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String patientId = entry.getKey();
            JsonNode body = entry.getValue();

            History h = new History();
            h.setDiagnosis(body.path("diagnosis").asText(""));
            h.setNote(body.path("note").asText(""));

            JsonNode vitalsNode = body.has("Vitals") ? body.path("Vitals") : body.path("vitals");
            if (!vitalsNode.isMissingNode() && !vitalsNode.isNull()) {
                Vitals.Builder builder = new Vitals.Builder();

                String bpRaw = vitalsNode.has("bloodPreesure")
                        ? vitalsNode.path("bloodPreesure").asText("")
                        : vitalsNode.path("blood pressure").asText("");
                if (!bpRaw.isEmpty()) {
                    builder.bp(bpRaw);
                }

                if (vitalsNode.hasNonNull("temperature")) {
                    builder.temperature((float) vitalsNode.get("temperature").asDouble());
                }
                if (vitalsNode.hasNonNull("oxygenPercentage")) {
                    builder.oxygenPercentage((float) vitalsNode.get("oxygenPercentage").asDouble());
                }

                JsonNode hrNode = vitalsNode.has("heartRate")
                        ? vitalsNode.get("heartRate")
                        : vitalsNode.get("heartrate");
                if (hrNode != null && !hrNode.isNull()) {
                    builder.heartRate(hrNode.asInt());
                }

                h.setVitals(builder.build());
            }

            TreeSet<Appointment> appointmentList = new TreeSet<>();
            JsonNode apptsNode = body.path("Appointments");
            if (apptsNode.isArray()) {
                for (JsonNode apptNode : apptsNode) {
                    appointmentList.add(toAppointment(apptNode));
                }
            } else if (apptsNode.isObject()) {
                appointmentList.add(toAppointment(apptsNode));
            }
            h.setAppointments(appointmentList);
            records.put(patientId, h);
        }

        this.dirty = false;
    }

    private Appointment toAppointment(JsonNode apptNode) {
        String id = apptNode.path("Id").asText("");
        String docVal = apptNode.has("Doctor")
                ? apptNode.path("Doctor").asText("")
                : apptNode.path("doctor").asText("");
        AppointmentStatus status = AppointmentStatus.fromString(apptNode.path("status").asText(""));
        Date apptDate = new Date(apptNode.path("date").asText(""));

        return new Appointment(id, status, apptDate, new Doctor(docVal));
    }

    public void saveToFile() throws IOException {
        Path path = Path.of(this.file);
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        mapper.writeValue(path.toFile(), toJsonNode());
        this.dirty = false;
    }

    public ObjectNode toJsonNode() {
        ObjectNode root = mapper.createObjectNode();
        if (records == null) {
            return root;
        }

        for (Map.Entry<String, History> entry : records.entrySet()) {
            String patientId = entry.getKey();
            History history = entry.getValue();
            if (history == null) {
                root.putNull(patientId);
                continue;
            }

            ObjectNode patientNode = mapper.createObjectNode();

            Vitals vitals = history.getVitals();
            if (vitals != null) {
                ObjectNode vitalsNode = mapper.createObjectNode();
                String bp = vitals.getBloodPressure();
                vitalsNode.put("bloodPreesure", bp != null ? bp : "");

                if (vitals.getTemperature() != null) {
                    vitalsNode.put("temperature", vitals.getTemperature());
                } else {
                    vitalsNode.putNull("temperature");
                }

                if (vitals.getOxygenPercentage() != null) {
                    vitalsNode.put("oxygenPercentage", vitals.getOxygenPercentage());
                } else {
                    vitalsNode.putNull("oxygenPercentage");
                }

                if (vitals.getHeartRate() != null) {
                    vitalsNode.put("heartRate", vitals.getHeartRate());
                } else {
                    vitalsNode.putNull("heartRate");
                }

                patientNode.set("Vitals", vitalsNode);
            } else {
                patientNode.putNull("Vitals");
            }

            patientNode.put("diagnosis", history.getDiagnosis() != null ? history.getDiagnosis() : "");
            patientNode.put("note", history.getNote() != null ? history.getNote() : "");

            ArrayNode apptsArray = mapper.createArrayNode();
            if (history.getAppointments() != null) {
                for (Appointment appt : history.getAppointments()) {
                    if (appt == null) {
                        continue;
                    }
                    ObjectNode apptNode = mapper.createObjectNode();
                    apptNode.put("Id", appt.getId() != null ? appt.getId() : "");
                    apptNode.put("status", appt.getStatus() != null ? appt.getStatus().name() : "");
                    apptNode.put("date", appt.getDate() != null && appt.getDate().getDate() != null
                            ? appt.getDate().getDate()
                            : "");

                    Doctor doctor = appt.getDoctor();
                    apptNode.put("Doctor", doctor != null && doctor.getName() != null ? doctor.getName() : "");

                    apptsArray.add(apptNode);
                }
            }
            patientNode.set("Appointments", apptsArray);

            root.set(patientId, patientNode);
        }

        return root;
    }
}
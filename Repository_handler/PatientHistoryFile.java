import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

class PatientHistoryFile {
    private static PatientHistoryFile patienthistoryinstance;
    private final String file;
    private final Map<String, History> records;
    private final List<String> availableIds;
    private final ObjectMapper mapper;
    private boolean dirty;           //used when doctor exits update panel to check if changes were made and if so sav to file
    private PatientHistoryFile(String file) {
        this.file = file;
        this.records = new LinkedHashMap<>();
        this.availableIds = new ArrayList<>();
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public static void createInstance() {
        if (patienthistoryinstance == null) {
            patienthistoryinstance = new PatientHistoryFile("patientshistory.json");
        }
    }

    public static PatientHistoryFile getInstance() {
        if (patienthistoryinstance == null) {
            createInstance();
        }
        return patienthistoryinstance;
    }

    public Map<String, History> getRecords() {
        return records;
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
            String updated = current.isBlank() ? extraText : current + "; " + extraText;
            h.addDiagnosis(updated);
            this.dirty = true;
        }
    }

    public void updateVitals(String patientId, Vitals updatedVitals) {
        History h = records.get(patientId);
        if (h != null) {
            h.setVitals(updatedVitals);
            this.dirty = true;
        }
    }

    public void saveIfDirty() throws IOException {
        if (this.dirty) {
            saveToFile();
            this.dirty = false;
        }
    }
    public void parsePatientFile() throws IOException {
        Path path = Path.of(this.file);
        if (!path.toFile().exists()) {
            records.clear();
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
                Vitals vitals = new Vitals();
                String bpRaw = vitalsNode.has("bloodPreesure")
                        ? vitalsNode.path("bloodPreesure").asText("")
                        : vitalsNode.path("blood pressure").asText("");
                vitals.setBloodPressure(new bloodPreesure(bpRaw));

                if (vitalsNode.hasNonNull("temperature")) {
                    vitals.setTemperature(vitalsNode.get("temperature").asDouble());
                }
                if (vitalsNode.hasNonNull("oxygenPercentage")) {
                    vitals.setOxygenPercentage(vitalsNode.get("oxygenPercentage").asInt());
                }
                JsonNode hrNode = vitalsNode.has("heartRate")
                        ? vitalsNode.get("heartRate")
                        : vitalsNode.get("heartrate");
                if (hrNode != null && !hrNode.isNull()) {
                    vitals.setHeartRate(hrNode.asInt());
                }
                h.setVitals(vitals);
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
    }

    private static Appointment toAppointment(JsonNode apptNode) {
        String idVal = apptNode.has("Id") ? apptNode.path("Id").asText("") : apptNode.path("id").asText("");
        String docVal = apptNode.has("Doctor") ? apptNode.path("Doctor").asText("") : apptNode.path("doctor").asText("");
        AppointmentStatus status = AppointmentStatus.fromString(apptNode.path("status").asText(""));
        Date apptDate = new Date(apptNode.path("date").asText(""));

        Appointment appt = new Appointment(status, apptDate, new Doctor(docVal));

        return appt;
    }

    public void saveToFile() throws IOException {
        mapper.writeValue(Path.of(this.file).toFile(), toJsonNode());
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
                bloodPreesure bp = vitals.getBloodPressure();
                vitalsNode.put("bloodPreesure", bp != null && bp.getReading() != null ? bp.getReading() : "");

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
                    apptNode.put("status", appt.getStatus() != null ? appt.getStatus() : "");

                    date apptDate = appt.getDate();
                    apptNode.put("date", apptDate != null && apptDate.getRawDate() != null ? apptDate.getRawDate() : "");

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
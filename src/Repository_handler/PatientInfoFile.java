package Repository_handler;

import PatientHistory.*;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

class PatientInfoFile {
    private static PatientInfoFile patientinfoinstance;
    private final Path file;
    private final String rawJson;
    private final boolean rawJsonString;
    private ArrayList<Patient> patients = new ArrayList<>();
    private boolean dirty = false;

    // Constructor 1: file Path
    public PatientInfoFile(Path file) {
        this(file, null, false);
    }

    // Constructor 2: raw JSON string when isRawJsonString == true
    public PatientInfoFile(String jsonContent, boolean isRawJsonString) {
        this(null, jsonContent, isRawJsonString);
    }

    private PatientInfoFile(Path file, String rawJson, boolean isRawJsonString) {
        this.file = file;
        this.rawJson = rawJson;
        this.rawJsonString = isRawJsonString;
    }

    public static PatientInfoFile getInstance() {
        if (patientinfoinstance == null) {
            patientinfoinstance = new PatientInfoFile(Path.of("patientsInfo.json"));
        }
        return patientinfoinstance;
    }

    public Path getFile() {
        return file;
    }

    public boolean isDirty() {
        return dirty;
    }

    public static Patient parsePatient(String patientId, JSONObject data) {
        String name = data.optString("name", "");
        String phone = data.optString("phone", "");
        String address = data.optString("adress", "");
        String emergencyContact = data.optString("emergency Contact", "");

        Date dateOfBirth = null;
        if (!data.isNull("date of birth")) {
            String rawDob = data.optString("date of birth", "").trim();
            if (!rawDob.isEmpty()) {
                dateOfBirth = new Date(rawDob);
            }
        }

        return new Patient(patientId, name, phone, address, dateOfBirth, emergencyContact);
    }

    public List<Patient> loadPatientsInfo() throws IOException {
        String content;
        if (rawJsonString) {
            content = rawJson;
        } else {
            if (file == null || !Files.exists(file)) {
                this.patients = new ArrayList<>();
                this.dirty = false;
                return this.patients;
            }
            content = Files.readString(file, StandardCharsets.UTF_8);
        }

        JSONObject root = new JSONObject(content);
        ArrayList<Patient> loaded = new ArrayList<>();

        for (String patientId : root.keySet()) {
            JSONObject entry = root.getJSONObject(patientId);
            loaded.add(parsePatient(patientId, entry));
        }

        this.patients = loaded;
        this.dirty = false;
        return this.patients;
    }

    public JSONObject toJsonObject(Patient p) {
        JSONObject entry = new JSONObject();
        entry.put("name", p.getName());
        entry.put("phone", p.getPhone());
        entry.put("adress", p.getAddress());

        if (p.getDateOfBirth() != null) {
            Date dob = p.getDateOfBirth();
            entry.put("date of birth", dob.getDate());
        } else {
            entry.put("date of birth", JSONObject.NULL);
        }

        entry.put("emergency Contact", p.getEmergencyContact());
        return entry;
    }

    public void savePatientsInfo() throws IOException {
        if (rawJsonString || file == null) {
            return;
        }

        JSONObject root = new JSONObject();
        if (patients != null) {
            for (Patient p : patients) {
                root.put(p.getId(), toJsonObject(p));
            }
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tempFile = parent != null
                ? Files.createTempFile(parent, "patients_", ".tmp")
                : Files.createTempFile("patients_", ".tmp");

        try {
            Files.writeString(tempFile, root.toString(2), StandardCharsets.UTF_8);
            Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING);
            this.dirty = false;
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    public void saveAll() throws IOException {
        if (this.dirty) {
            savePatientsInfo();
        }
    }

    public boolean addPatient(Patient patient) {
        if (patient == null || patient.getId() == null || patient.getId().isBlank()) {
            return false;
        }
        if (this.patients == null) {
            this.patients = new ArrayList<>();
        }
        if (searchPatientById(patient.getId()) != null) {
            return false;
        }

        this.patients.add(patient);
        this.dirty = true;
        return true;
    }

    public List<Patient> searchPatientByName(String name) {
        List<Patient> pat = new ArrayList<>();
        if (patients == null || name == null) {
            return pat;
        }
        for (Patient p : patients) {
            if (p.getName() != null && p.getName().equalsIgnoreCase(name)) {
                pat.add(p);
            }
        }
        return pat;
    }

    public Patient searchPatientById(String id) {
        if (patients == null || id == null) {
            return null;
        }
        for (Patient p : patients) {
            if (id.equals(p.getId())) {
                return p;
            }
        }
        return null;
    }

    public boolean removePatientById(String id) {
        Patient p = searchPatientById(id);
        if (p == null) {
            return false;
        }
        patients.remove(p);
        this.dirty = true;
        return true;
    }

    public boolean updatePatient(String id, PatientUpdate patch) {
        Patient p = searchPatientById(id);
        if (p == null || patch == null) {
            return false;
        }
        applyUpdate(patch, p);
        this.dirty = true;
        return true;
    }

    public void applyUpdate(PatientUpdate patch, Patient p) {
        if (patch.name != null) {
            p.setName(patch.name);
        }
        if (patch.phone != null) {
            p.setPhoneNumber(patch.phone);
        }
        if (patch.address != null) {
            p.setAddress(patch.address);
        }
        if (patch.dateOfBirth != null) {
            p.setDateOfBirth(patch.dateOfBirth);
        }
        if (patch.emergencyContact != null) {
            p.setEmergencyContact(patch.emergencyContact);
        }
    }
}
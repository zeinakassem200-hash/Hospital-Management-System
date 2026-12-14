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
    private final String source;
    private final boolean rawJsonString;
    private ArrayList<Patient> patients = new ArrayList<>();
    private boolean dirty = false;

    // Constructor 1: file path
    public PatientInfoFile(String filePath) {
        this(filePath, false);
    }

    // Constructor 2: raw JSON string when isRawJsonString == true
    public PatientInfoFile(String sourceOrJson, boolean isRawJsonString) {
        this.source = sourceOrJson;
        this.rawJsonString = isRawJsonString;
    }

    public static PatientInfoFile getInstance() {
        if (patientinfoinstance == null) {
            patientinfoinstance = new PatientInfoFile("patientsInfo.json", false);
        }
        return patientinfoinstance;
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
            content = source;
        } else {
            Path path = Path.of(source);
            if (!Files.exists(path)) {
                this.patients = new ArrayList<>();
                this.dirty = false;
                return this.patients;
            }
            content = Files.readString(path, StandardCharsets.UTF_8);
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
        if (rawJsonString) {
            return;
        }

        JSONObject root = new JSONObject();
        if (patients != null) {
            for (Patient p : patients) {
                root.put(p.getId(), toJsonObject(p));
            }
        }

        Path targetPath = Path.of(source);
        Path parent = targetPath.toAbsolutePath().getParent();
        Path tempFile = parent != null
                ? Files.createTempFile(parent, "patients_", ".tmp")
                : Files.createTempFile("patients_", ".tmp");

        try {
            Files.writeString(tempFile, root.toString(2), StandardCharsets.UTF_8);
            Files.move(tempFile, targetPath, StandardCopyOption.REPLACE_EXISTING);
            this.dirty = false;
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // Save only when changes were made in memory
    public  void saveAll() throws IOException {
        if (this.dirty) {
            savePatientsInfo();
        }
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
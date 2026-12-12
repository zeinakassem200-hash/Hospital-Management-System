import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;               
class PatientInfoFile{                    //make one constructor for file path and one for string                                      
     private static PatientInfoFile patientinfoinstance;
     String file;
     ArrayList<Patient> patients; 
     private PatientInfoFile(String file){
      this.file=file;
     }
public  static void getInstance(){
    if (patientinfoinstance==null) 
     patientinfoinstance= new PatientInfoFile("patientsInfo.json");
      
 }
 public static Patient parsePatient(String patientId, JSONObject data) {
    String name = data.optString("name", "");
    String phone = data.optString("phone", "");
    String address = data.optString("adress", ""); 
    String emergencyContact = data.optString("Emergency Contact", "");

    Date dateOfBirth = null;
    if (!data.isNull("date of birth")) {
        String rawDob = data.getString("Date of Birth").trim();
        
        dateOfBirth = new Date(rawDob);
    }

    return new Patient(patientId, name, phone, address, dateOfBirth, emergencyContact);
}
 void loadPatientsInfo() throws IOExxception{
        String content = Files.readString(file, StandardCharsets.UTF_8);
        JSONObject root = new JSONObject(content);
        List<Patient> patients = new ArrayList<>();

        for (String patientId : root.keySet()) {
            JSONObject entry = root.getJSONObject(patientId);
            patients.add(parsePatient(patientId, entry));
        }
        return patients;
    }

 JSONObject toJsonObject(Patient p) {
    JSONObject entry = new JSONObject();
    entry.put("name", p.getName());
    entry.put("phone", p.getPhone());
    entry.put("adress", p.getAddress());

    if (p.getDateOfBirth() != null) {
        Date dob = p.getDateOfBirth();
        entry.put("date of birth",dob.getDate());
    } else {
        entry.put("date of birth", JSONObject.NULL);
    }
   
    entry.put("Emergency Contact", p.getEmergencyContact());
    return entry;
 }
  void savePatientsInfo(){
    JSONObject root = new JSONObject();

        for (Patient p : patients) {
            root.put(p.getId(), toJsonObject(p));
        }
        Path targetPath = Path.of(filePath);   // converts patients.json into path
        Path parent = targetPath.toAbsolutePath().getParent();
        Path tempFile = parent != null
                ? Files.createTempFile(parent, "patients_", ".tmp")
                : Files.createTempFile("patients_", ".tmp");

        try {
            Files.writeString(tempFile, root.toString(2), StandardCharsets.UTF_8);
            Files.move(tempFile, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

  
  List<Patient> searchPatientByName(String name){       //returns all patients with a certain name
    List<Patient> pat=new ArrayList<>();
    if (patients==null)
        return null;
    for (Patient p: patients)
        if (p.getName()== name)  
            pat.append(p);
    return pat;
                                                       //fullname
  }
   Patient searchPatientById(String Id){
    if (patients==null)
        return null;
    for (Patient p: patients)
        if (p.getId().equals(Id))  
            return p;
    return null;     
  }
   boolean removePatientbyId (String Id) throws IOException{
    Patient p=searchPatientById(Id); 
    if (p==null)
        return false;  
        patients.remove(p);
        String content = Files.readString(file, StandardCharsets.UTF_8);
        JSONObject root = new JSONObject(content);
        root.remove(Id);
        Files.writeString(Path.of(file), root.toString(2), StandardCharsets.UTF_8);
        return true;
    }
 
   boolean updatePatient(String Id,PatientUpdate patch) throws IOException{      //when user updates any field only that field is set inside patch
    Patient p=searchPatientById(Id);         
    if (p==null)
        return false; 
    applyUpdate(patch,p); 
    savePatientsInfo(); 
    return true;
    }
     void applyUpdate(PatientUpdate patch , Patient p) {
    
    if (patch.name != null) {
        p.setName(patch.name);
    }
    if (patch.phone != null) {
        p.setPhoneNumber( patch.phone);
    }
    if (patch.address != null) {
        p.setAddress(patch.address);
    }
    if (patch.dateOfBirth != null) {
        p.setDateOfBirth (patch.dateOfBirth);
    }
    if (patch.emergencyContact != null) {
        p.setEmergencyContact( patch.emergencyContact);
    }
}
}
   


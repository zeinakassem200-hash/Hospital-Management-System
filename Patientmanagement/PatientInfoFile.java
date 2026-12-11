import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;                //unfinished 
class PatientInfoFile{
     private static PatientInfoFile patientinfoinstance;
     String file;
     ArrayList<Patient> patients; 
     private PatientInfoFile(String file){
      self.file=file;
     }
public  static void getInstance(){
    if (self.patientinfoinstance==null) 
     patientinfoinstance= new PatientInfoFile("patientsInfo.json");
      
 }
 void  loadPatientsInfo(){
     Gson gson = new Gson();
     Type listType = new TypeToken<List<Patient>>() {}.getType();
     Gson gson = new Gson();
     Type listType = new TypeToken<List<Patient>>() {}.getType();
     try (FileReader reader = new FileReader("file")) {
            patients = gson.fromJson(reader, listType);
        }

  }
  void savePatientsInfo(){
     Gson gson = new GsonBuilder().setPrettyPrinting().create();
     try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(patients, writer);
        }

  }



}
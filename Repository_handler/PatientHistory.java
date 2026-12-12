import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
class PatientHistoryFile{
     private static PatientHistoryFile patienthistoryinstance;
     private String file;
     private ArrayList<History> history; 
     private PatienHistoryFile(String file){
      this.file=file;
     }
public static void getInstance(){
    if (this.patientinfoinstance==null) 
     patienthistoryinstancef= new patienthistoryinstance("patientshistory.json");
      
 }
 void loadPatientsInfo(){
     Gson gson = new Gson();
     Type listType = new TypeToken<List<History>>() {}.getType();
     Gson gson = new Gson();
     Type listType = new TypeToken<List<History>>() {}.getType();
     try (FileReader reader = new FileReader("file")) {
            history = gson.fromJson(reader, listType);
        }

  }
  void savePatientsInfo(){
     Gson gson = new GsonBuilder().setPrettyPrinting().create();
     try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(patients, writer);
        }
        
  }



}
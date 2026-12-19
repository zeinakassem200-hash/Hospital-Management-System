package Pharmacy;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class PharmacyRepository {
    private final Path medicineFile, prescriptionFile;
    public PharmacyRepository(Path dataDirectory){medicineFile=dataDirectory.resolve("medicines.csv"); prescriptionFile=dataDirectory.resolve("prescriptions.csv");}
    public synchronized List<Medicine> loadMedicines() throws IOException {
        List<Medicine> list=new ArrayList<>(); if(!Files.exists(medicineFile)) return list;
        for(String line:Files.readAllLines(medicineFile,StandardCharsets.UTF_8)){if(line.isBlank())continue; String[] p=line.split("\t",-1); if(p.length!=7)continue;
            list.add(new Medicine(dec(p[0]),dec(p[1]),dec(p[2]),Integer.parseInt(p[3]),Integer.parseInt(p[4]),Double.parseDouble(p[5]),p[6].isBlank()?null:LocalDate.parse(p[6])));
        } return list;
    }
    public synchronized void saveMedicines(List<Medicine> list) throws IOException {
        Files.createDirectories(medicineFile.toAbsolutePath().getParent()); List<String> lines=new ArrayList<>();
        for(Medicine m:list) lines.add(enc(m.getId())+"\t"+enc(m.getName())+"\t"+enc(m.getCategory())+"\t"+m.getStock()+"\t"+m.getReorderLevel()+"\t"+m.getUnitPrice()+"\t"+(m.getExpiryDate()==null?"":m.getExpiryDate()));
        Files.write(medicineFile,lines,StandardCharsets.UTF_8);
    }
    public synchronized List<String[]> loadPrescriptionRows() throws IOException {List<String[]> rows=new ArrayList<>(); if(Files.exists(prescriptionFile)) for(String l:Files.readAllLines(prescriptionFile)){if(!l.isBlank()) rows.add(l.split("\t",-1));} return rows;}
    public synchronized void savePrescriptionRows(List<String[]> rows) throws IOException {Files.createDirectories(prescriptionFile.toAbsolutePath().getParent()); List<String> lines=new ArrayList<>(); for(String[] r:rows) lines.add(String.join("\t",r)); Files.write(prescriptionFile,lines,StandardCharsets.UTF_8);}
    // Store ordinary text directly. Tabs and new lines are replaced so each record stays on one line.
    static String enc(String s){return s == null ? "" : s.replace("\t", " ").replace("\n", " ").replace("\r", " ");}
    static String dec(String s){return s;}
}

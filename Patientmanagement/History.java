import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

class History {                     
    private Set<String> allergies;
    private TreeSet<Appointment> appointments;
    private Vitals vitals;
    private String diagnosis; 
    private String note;

    
    History() {
        this.allergies = new HashSet<>();     
        this.appointments = new TreeSet<>();
        this.vitals=null;
    }

    private History(Builder builder) {
        this.allergies = builder.allergies;
        this.appointments = builder.appointments;
        this.vitals = builder.vitals;
        this.diagnosis=builder.diagnosis;
        this.note=builder.note;
    }
    public String getNote(){
        return note;
    }
    public String getDiagnosis(){
        return diagnosis;
    }
    public boolean setNote(String s){
        note=s;
        return true;
    }
    public boolean addNote(String s){
        this.note=this.note + "\n" + s;
        return true;
    }
    public boolean setDiagnosis(String d){
        diagnosis=d;
        return true;
    }
    public boolean addDiagnosis(String d){
        this.diagnosis=this.diagnosis+"\n" + d;
        return true;
    }
    public boolean addAllergy(String allergy) {
        if (allergy == null || allergy.isBlank()) {
            return false;
        }
        return allergies.add(allergy.toLowerCase().trim());
    }

    public Set<String> getAllergies() {
        return allergies;
    }

    public TreeSet<Appointment> getAppointments() {
        return appointments;
    }
    public boolean setAppointments(TreeSet<Appointment> apts){
        this.appointments=apts;
        return true;

    }

    public Vitals getVitals() {
        return vitals;
    }
    public boolean setVitals(Vitals v){
            this.vitals=v;
            return true;

    }

     static class Builder {
        private Set<String> allergies = new HashSet<>();
        private TreeSet<Appointment> appointments = new TreeSet<>();
        private Vitals vitals;
        private String diagnosis; 
        private String note;


        public Builder() {}

        public Builder allergies(List<String> allergies) {
            this.allergies = new HashSet<>();
            if (allergies != null) {
                for (String item : allergies) {
                    if (item != null && !item.isBlank()) {
                        this.allergies.add(item.toLowerCase().trim());
                    }
                }
            }
            return this;
        }

        public Builder appointments(List<Appointment> appointments) {
            this.appointments = new TreeSet<>();
            if (appointments != null) {
                this.appointments.addAll(appointments);
            }
            return this;
        }

        public Builder vitals(Vitals v) {
            if (v != null) {
                this.vitals = v;
            }
            return this;
        }
        public Builder diagnosis(String d) {
            if (d != null) {
                this.diagnosis = d;
            }
            return this;
        }
        public Builder note(String n) {
            if (n != null) {
                this.note =n;
            }
            return this;
        }



        public History build() {
            return new History(this);
        }
    }
}
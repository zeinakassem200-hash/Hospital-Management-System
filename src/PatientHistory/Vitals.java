package PatientHistory;
public class Vitals{
    private bloodPressure bp;
    private Float temperature;               //using wrapper classes because if fields are missing i want json to process them as null
    private Float oxygenPercentage; 
    private Integer heartRate;
    Vitals(Builder b){
       bp=b.bp;
       temperature=b.temperature;
       oxygenPercentage=b.oxygenPercentage;
       heartRate=b.heartRate;
    } 
    public String getBloodPressure(){
        return bp.getBloodPressure();
    }
    public Float getTemperature(){
        return temperature;
    }
    public boolean setTemperature(Float temp){
           this.temperature=temp;
           return true;
    }
     public Float getOxygenPercentage(){
        return oxygenPercentage;
    }
    public boolean setOxygenPercentage(Float oxygenPercentage){
        this.oxygenPercentage=oxygenPercentage;
        return true;
    }
     public Integer getHeartRate(){
        return heartRate;
    }
    public boolean  setHeartRate(Integer hr){
     heartRate=hr;
     return true;
    }
    public boolean setBloodPressure(String s){
        bp=new bloodPressure(s);
        return true;
    }


    public
    static class Builder{ 
    bloodPressure bp;
    Float temperature;               
    Float oxygenPercentage; 
    Integer heartRate;  
    public Builder(){
     
    }
    public Builder bp(String bp){
        this.bp=new bloodPressure(bp);
        return this;
    }
    public Builder temperature(Float temperature){
        this.temperature=temperature;
        return this;
    } 
     public Builder oxygenPercentage(Float op){
        this.oxygenPercentage=op;
        return this;
    }
     public Builder heartRate(Integer hr){
        this.heartRate=hr;
        return this;
    }
     public Vitals build() {
            return new Vitals(this);
    }



    }


}
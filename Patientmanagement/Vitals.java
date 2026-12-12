 class BloodPressure{
        int num;
        int denum; 
        BloodPressure(int num,int denum){
            this.num=num;
            this.denum=denum;
        }
}
public class Vitals{
    private BloodPressure bp;
    private Float temperature;               //using wrapper classes because if fields are missing i want json to process them as null
    private Float oxygenPercentage; 
    private Integer heartRate;
    Vitals(Builder b){
       bp=b.bp;
       temperature=b.temperature;
       oxygenPercentage=b.oxygenPercentage;
       heartRate=b.heartRate;
    } 
    public BloodPressure getBloodPressure(){
        return bp;
    }
    public Float getTemperature(){
        return temperature;
    }
     public Float getOxygenPercentage(){
        return oxygenPercentage;
    }
     public Integer getHeartRate(){
        return heartRate;
    }
    public boolean setBloodPressure(int num,int denum){
        bp.num=num; bp.denum=denum;
        return true;
    }


    public
    static class Builder{ 
    BloodPressure bp;
    Float temperature;               
    Float oxygenPercentage; 
    Integer heartRate;  
    Builder(){

    }
    public Builder bp(BloodPressure bp){
        this.bp=bp;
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
 class BloodPressure{
        int num;
        int denum; 
        BloodPressure(int num,int denum){
            this.num=num;
            this.denum=denum;
        }
}
public class Vitals{
    BloodPressure bp;
    Float tempretaure;               //using wrapper classes because if fields are missing i want json to process them as null
    Float oxygenPercentage; 
    Integer heartRate;
    Vitals(Builder b){
       bp=b.bp;
       tempretaure=b.tempretaure;
       oxygenPercentage=b.oxygenPercentage;
       heartRate=b.heartRate;
    } 
    static class Builder{ 
    BloodPressure bp;
    Float tempretaure;               
    Float oxygenPercentage; 
    Integer heartRate;  
    Builder(){

    }
    public Builder bp(BloodPressure bp){
        this.bp=bp;
        return this;
    }
    public Builder temperature(Float temperature){
        this.tempretaure=temperature;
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
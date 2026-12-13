 class bloodPressure{
        int num;
        int denum; 
        bloodPressure(String s){

            String[] parts=s.split("/");
            try{
            this.num=Integer.parseInt(parts[0].trim());
            this.denum=Integer.parseInt(parts[1].trim());} 
            catch(NumberFormatException e){
                System.out.println("Invalid blood pressure , must be in the format n1/n2 ");
            }
        }
       public String getBloodPressure(){
          return num + "/" + denum;
       }
}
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
     public Float getOxygenPercentage(){
        return oxygenPercentage;
    }
     public Integer getHeartRate(){
        return heartRate;
    }
    public boolean setbloodPressure(String s){
        bp=new bloodPressure(s);
        return true;
    }


    public
    static class Builder{ 
    bloodPressure bp;
    Float temperature;               
    Float oxygenPercentage; 
    Integer heartRate;  
    Builder(){

    }
    public Builder bp(bloodPressure bp){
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
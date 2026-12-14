package PatientHistory;
public class bloodPressure {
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


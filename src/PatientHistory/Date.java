 // maybe split into a date parser class and a date class
package PatientHistory;
public class Date implements Comparable<Date>{
public String date;
public int day;
public int month;
public int year;
public Time time;
class Time implements Comparable<Time>{
    public int hour;
    public int minute;
    public String time;
    Time(String time){
         if (time == null || time.isBlank()) {
            throw new IllegalArgumentException("Time string cannot be null or blank");
        }
        String[] parts = time.trim().split(":");
         if (parts.length != 2) {
            throw new IllegalArgumentException("Expected format hour:minute");
        }
         
        this.time=time.trim();
        int hour = Integer.parseInt(parts[0].trim());
        if (hour>22)
            throw new IllegalArgumentException("Invalid Hour");   
        int minute= Integer.parseInt(parts[1].trim());
        if (minute>59)
             throw new IllegalArgumentException("Invalid minute");
        this.hour =hour;
        this.minute = minute;
       


    }
    public String getTime(){
        return this.time;
    }
    @Override
    public int compareTo(Time other){
        int i=Integer.compare(this.hour,other.hour);
        if (i!=0)
            return i; 
        return Integer.compare(this.minute,other.minute);
    }

}
public Date(String date){
        if (date == null || date.isBlank()) {
            throw new IllegalArgumentException("Date string cannot be null or blank");
        }

        String[] parts = date.trim().split("/");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected format dd/MM/yyyy, got: " + date);
        }
        try{
        this.date=date.trim();
        int first = Integer.parseInt(parts[0].trim());
        int second = Integer.parseInt(parts[1].trim());
        int parsedYear = Integer.parseInt(parts[2].trim());
        this.day = first;
        this.month = second;
        this.year = parsedYear;} 
        catch(Exception  e){
          System.err.println(e.getMessage());
        }
     }
public Date(String date ,String t){
    this(date); 
    time=new Time(t);

}
     
    public String getDate(){

         return this.date;
    }
    public String getTime(){
        return time.getTime();
    }
    @Override
    public int compareTo(Date other) {
        if (other == null) return 1;

        int byYear = Integer.compare(this.year, other.year);
        if (byYear != 0) return byYear;

        int byMonth = Integer.compare(this.month, other.month);
        if (byMonth != 0) return byMonth;
        int byDay=Integer.compare(this.day, other.day);
        if (byDay!=0) return byDay;
        int byTime=0;
        if(time!=null){
            byTime=other.time.compareTo(this.time);
        } 
         return byTime;

    }

    }
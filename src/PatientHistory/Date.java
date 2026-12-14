 // maybe split into a date parser class and a date class
package PatientHistory;
public class Date implements Comparable<Date>{
String date;
public int day;
public int month;
public int year;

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
     
    public String getDate(){
        return this.date;
    }
    @Override
    public int compareTo(Date other) {
        if (other == null) return 1;

        int byYear = Integer.compare(this.year, other.year);
        if (byYear != 0) return byYear;

        int byMonth = Integer.compare(this.month, other.month);
        if (byMonth != 0) return byMonth;

        return Integer.compare(this.day, other.day);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Date that = (Date) o;
        return day == that.day && month == that.month && year == that.year;
    }}

public class Date implements Comparable<Date>{
int day;
int month;
int year;
Date(String date){
        if (dateStr == null || dateStr.isBlank()) {
            throw new IllegalArgumentException("Date string cannot be null or blank");
        }

        String[] parts = dateStr.trim().split("/");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected format MM/dd/yyyy, got: " + dateStr);
        }

        int first = Integer.parseInt(parts[0].trim());
        int second = Integer.parseInt(parts[1].trim());
        int parsedYear = Integer.parseInt(parts[2].trim());

        this.day = first;
        this.month = second;
        this.year = parsedYear;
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
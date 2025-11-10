/**
 * Media.java
 * Abstract base class for Part 2.
 */

public abstract class Media {
    protected char type;
    protected String title;
    protected String keyName;
    protected int rating;
    protected String genre;
    protected int length;
    protected int yearReleased;

    public Media() {
        this('U', "", "", 0, "", 0, 0);
    }

    public Media(char type, String title, String keyName, int rating, String genre, int length, int yearReleased) {
        this.type = type;
        this.title = title == null ? "" : title;
        this.keyName = keyName == null ? "" : keyName;
        this.rating = rating;
        this.genre = genre == null ? "" : genre;
        this.length = length;
        this.yearReleased = yearReleased;
    }

    public char getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getKeyName() {
        return keyName;
    }

    public int getRating() {
        return rating;
    }

    public String getGenre() {
        return genre;
    }

    public int getLength() {
        return length;
    }

    public int getYearReleased() {
        return yearReleased;
    }

    public void setType(char t) {
        this.type = t;
    }

    public void setTitle(String t) {
        this.title = t;
    }

    public void setKeyName(String k) {
        this.keyName = k;
    }

    public void setRating(int r) {
        this.rating = r;
    }

    public void setGenre(String g) {
        this.genre = g;
    }

    public void setLength(int l) {
        this.length = l;
    }

    public void setYearReleased(int y) {
        this.yearReleased = y;
    }

    // Each subclass must implement its printable representation for the report
    public abstract String print();

    // default toString to keep earlier report formatting, subclasses can reuse
    protected String formatRow(String typeLabel) {
        return String.format("%-1s  %-30s %-20s %3s  %-15s %5s  %4s",
                typeLabel,
                truncate(title, 30),
                truncate(keyName, 20),
                (rating <= 0 ? "-" : String.valueOf(rating)),
                truncate(genre, 15),
                (length <= 0 ? "-" : String.valueOf(length)),
                (yearReleased <= 0 ? "-" : String.valueOf(yearReleased)));
    }

    private String truncate(String s, int max) {
        if (s == null)
            return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}

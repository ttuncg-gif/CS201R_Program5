import java.util.*;

/**
 * Movie.java
 * Derived Movie class.
 */

public class Movie extends Media {
    private ArrayList<String> stars;

    public Movie() {
        super('M', "", "", 0, "", 0, 0);
        this.stars = new ArrayList<>();
    }

    public Movie(char type, String title, String keyName, int rating, String genre, int length, int yearReleased,
            ArrayList<String> stars) {
        super(type, title, keyName, rating, genre, length, yearReleased);
        this.stars = stars == null ? new ArrayList<>() : new ArrayList<>(stars);
    }

    public ArrayList<String> getStars() {
        return new ArrayList<>(stars);
    }

    public void setStars(ArrayList<String> s) {
        this.stars = s == null ? new ArrayList<>() : new ArrayList<>(s);
    }

    @Override
    public String print() {
        // base row plus stars appended for the report
        String base = formatRow("M");
        String starsLine = "";
        if (!stars.isEmpty()) {
            starsLine = "  Stars: " + String.join(", ", stars);
        }
        return base + (starsLine.isEmpty() ? "" : " " + starsLine);
    }
}

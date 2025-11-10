/**
 * Song.java
 * Derived Song class.
 */

public class Song extends Media {
    private boolean top40;

    public Song() {
        super('S', "", "", 0, "", 0, 0);
        this.top40 = false;
    }

    public Song(char type, String title, String keyName, int rating, String genre, int length, int yearReleased,
            boolean top40) {
        super(type, title, keyName, rating, genre, length, yearReleased);
        this.top40 = top40;
    }

    public boolean isTop40() {
        return top40;
    }

    public void setTop40(boolean t) {
        this.top40 = t;
    }

    @Override
    public String print() {
        String base = formatRow("S");
        String top = top40 ? "yes" : "no";
        return base + String.format("   Top40: %s", top);
    }
}

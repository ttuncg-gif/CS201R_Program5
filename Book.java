/**
 * Book.java
 * Derived Book class.
 */

public class Book extends Media {
    private int weeksNYT;

    public Book() {
        super('B', "", "", 0, "", 0, 0);
        this.weeksNYT = 0;
    }

    public Book(char type, String title, String keyName, int rating, String genre, int length, int yearReleased,
            int weeksNYT) {
        super(type, title, keyName, rating, genre, length, yearReleased);
        this.weeksNYT = weeksNYT;
    }

    public int getWeeksNYT() {
        return weeksNYT;
    }

    public void setWeeksNYT(int w) {
        this.weeksNYT = w;
    }

    @Override
    public String print() {
        String base = formatRow("B");
        return base + String.format("   WeeksNYT: %d", weeksNYT);
    }
}

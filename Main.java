import java.io.*;
import java.util.*;

public class Main {

    private ArrayList<Media> library = new ArrayList<>();
    private PrintWriter reportWriter;
    private PrintWriter errorWriter;

    private void logFileError(String record, String explanation) {
        errorWriter.println("ERROR: " + record);
        errorWriter.println("Previous record has " + explanation);
        errorWriter.println("------------------------------------------------------------");
    }

    private void logCommandError(String msg) {
        errorWriter.println(msg);
        errorWriter.println("------------------------------------------------------------");
    }

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        try {
            reportWriter = new PrintWriter(new FileWriter("report.txt"));
            errorWriter = new PrintWriter(new FileWriter("error.txt"));

            readDataFile("mediaList.txt");
            printTotals("Initial:");

            readCommandFile("mediaCommands.txt");
            printTotals("Final:");

            reportWriter.close();
            errorWriter.close();

        } catch (Exception e) {
        }
    }

    private void readDataFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {

            String line;
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty())
                    continue;

                String[] p = line.split(",", -1);

                if (p.length < 7) {
                    logFileError(line, "an error in a numeric field");
                    continue;
                }

                char type = p[0].trim().isEmpty() ? 'X' : p[0].trim().toUpperCase().charAt(0);
                String title = p[1].trim();
                String keyName = p[2].trim();
                String ratingStr = p[3].trim();
                String genre = p[4].trim();
                String lengthStr = p[5].trim();
                String yearStr = p[6].trim();

                Integer rating = safeInt(ratingStr);
                Integer length = safeInt(lengthStr);
                Integer year = safeInt(yearStr);

                // TYPE
                if (!(type == 'M' || type == 'B' || type == 'S')) {
                    logFileError(line, "an error in a numeric field");
                    continue;
                }

                // NON-NUMERIC ERRORS
                if (rating == null) {
                    logFileError(line,
                            "an java.lang.NumberFormatException: For input string: \"" + ratingStr + "\" error");
                    continue;
                }
                if (length == null) {
                    logFileError(line,
                            "an java.lang.NumberFormatException: For input string: \"" + lengthStr + "\" error");
                    continue;
                }
                if (year == null) {
                    logFileError(line,
                            "an java.lang.NumberFormatException: For input string: \"" + yearStr + "\" error");
                    continue;
                }

                // INVALID RANGES
                if (rating <= 0 || rating > 10) {
                    logFileError(line, "an error in the rating.");
                    continue;
                }
                if (length <= 0) {
                    logFileError(line, "an error in a numeric field");
                    continue;
                }
                if (year < 1920 || year > 2024) {
                    logFileError(line, "an error in year.");
                    continue;
                }

                // BUILD OBJECTS
                Media obj = null;

                if (type == 'M') {
                    ArrayList<String> stars = new ArrayList<>();
                    for (int i = 7; i < p.length; i++)
                        stars.add(p[i].trim());
                    obj = new Movie(type, title, keyName, rating, genre, length, year, stars);
                }

                else if (type == 'B') {
                    if (p.length < 8 || safeInt(p[7]) == null) {
                        logFileError(line,
                                "an java.lang.NumberFormatException: For input string: \"" + p[7] + "\" error");
                        continue;
                    }
                    int weeks = safeInt(p[7]);
                    obj = new Book(type, title, keyName, rating, genre, length, year, weeks);
                }

                else if (type == 'S') {
                    if (!(p[7].equals("0") || p[7].equals("1"))) {
                        logFileError(line,
                                "an java.lang.NumberFormatException: For input string: \"" + p[7] + "\" error");
                        continue;
                    }
                    boolean top40 = p[7].equals("1");
                    obj = new Song(type, title, keyName, rating, genre, length, year, top40);
                }

                library.add(obj);
            }

        } catch (Exception e) {
        }
    }

    private void readCommandFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {

            String line;
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty())
                    continue;

                reportWriter.println("----- Command: " + line + " -----");

                String[] p = line.split(",", -1);
                String cmd = p[0].trim().toUpperCase();

                switch (cmd) {

                    case "A":
                        handleA(p, line);
                        break;

                    case "M":
                    case "B":
                    case "S":
                        handleType(cmd.charAt(0), p, line);
                        break;

                    case "N":
                        handleNew(p, line);
                        break;

                    case "L":
                        handleL(p, line);
                        break;

                    case "F":
                        handleF(p, line);
                        break;

                    case "K":
                        handleK(p, line);
                        break;

                    case "T":
                        printTotals("Current:");
                        break;

                    case "Q":
                        reportWriter.println("End of commands.");
                        return;

                    default:
                        logCommandError("Invalid command.");
                }

                reportWriter.println();
            }

        } catch (Exception e) {
        }
    }

    private void handleA(String[] p, String line) {
        if (p.length == 1) {
            printAll();
            return;
        }

        Integer r = safeInt(p[1]);
        if (r != null) {
            if (r < 1 || r > 10) {
                logCommandError("Error in rating provided: " + r);
                return;
            }
            printAllWithRating(r);
        } else {
            printAllWithGenre(p[1].trim());
        }
    }

    private void handleType(char type, String[] p, String line) {
        if (p.length == 1) {
            printType(type);
            return;
        }

        Integer r = safeInt(p[1]);
        if (r != null) {
            if (r < 1 || r > 10) {
                logCommandError("Error in rating provided: " + r);
                return;
            }
            printTypeWithRating(type, r);
        } else {
            printTypeWithGenre(type, p[1].trim());
        }
    }

    private void handleNew(String[] p, String line) {
        if (p.length < 8)
            return;

        char type = p[1].trim().charAt(0);
        String title = p[2].trim();
        Integer rating = safeInt(p[4]);
        Integer length = safeInt(p[6]);
        Integer year = safeInt(p[7]);

        if (rating == null || rating <= 0 || rating > 10) {
            logCommandError(title + " contains an error in rating: " + p[4]);
            return;
        }
        if (length == null || length <= 0) {
            logCommandError(title + " contains an error in a numeric field");
            return;
        }
        if (year == null || year < 1920 || year > 2024) {
            logCommandError(title + " contains an error in the year: " + p[7]);
            return;
        }

        // FILE VALIDATION FOR EXTRA FIELDS
        Media obj = null;

        if (type == 'M') {
            ArrayList<String> stars = new ArrayList<>();
            for (int i = 8; i < p.length; i++)
                stars.add(p[i]);
            obj = new Movie(type, title, p[3], rating, p[5], length, year, stars);
        }

        if (type == 'B') {
            if (p.length < 9 || safeInt(p[8]) == null) {
                logCommandError(title + " contains an error in a numeric field");
                return;
            }
            int weeks = safeInt(p[8]);
            obj = new Book(type, title, p[3], rating, p[5], length, year, weeks);
        }

        if (type == 'S') {
            if (!(p[8].equals("0") || p[8].equals("1"))) {
                logCommandError(title + " contains an error in a numeric field");
                return;
            }
            boolean top40 = p[8].equals("1");
            obj = new Song(type, title, p[3], rating, p[5], length, year, top40);
        }

        library.add(obj);
    }

    private void handleL(String[] p, String line) {
        if (p.length < 2 || p[1].trim().isEmpty()) {
            logCommandError("Command L does not contain a string.");
            return;
        }

        String title = p[1].trim();
        for (Media m : library) {
            if (m instanceof Movie mv && mv.getTitle().equalsIgnoreCase(title)) {
                reportWriter.println("Stars: " + String.join(", ", mv.getStars()));
                return;
            }
        }
        logCommandError(title + " is not found in your list");
    }

    private void handleF(String[] p, String line) {
        if (p.length < 2 || p[1].trim().isEmpty()) {
            logCommandError("Command F does not contain a string.");
            return;
        }

        String actor = p[1].trim();
        boolean found = false;

        for (Media m : library) {
            if (m instanceof Movie mv) {
                if (mv.getStars().stream().anyMatch(s -> s.equalsIgnoreCase(actor))) {
                    reportWriter.println(mv.getTitle());
                    found = true;
                }
            }
        }

        if (!found)
            logCommandError(actor + " is not in any movies in your list");
    }

    private void handleK(String[] p, String line) {
        if (p.length < 2 || p[1].trim().isEmpty()) {
            logCommandError("Command K does not contain a string.");
            return;
        }

        String key = p[1].trim();
        boolean found = false;

        for (Media m : library) {
            if (m.getKeyName().equalsIgnoreCase(key)) {
                reportWriter.println(m.print());
                found = true;
            }
        }

        if (!found)
            logCommandError(key + " is not in any media in your list");
    }

    private void printAll() {
        for (Media m : library)
            reportWriter.println(m.print());
    }

    private void printAllWithRating(int r) {
        for (Media m : library)
            if (m.getRating() >= r)
                reportWriter.println(m.print());
    }

    private void printAllWithGenre(String g) {
        for (Media m : library)
            if (m.getGenre().equalsIgnoreCase(g))
                reportWriter.println(m.print());
    }

    private void printType(char t) {
        for (Media m : library)
            if (m.getType() == t)
                reportWriter.println(m.print());
    }

    private void printTypeWithRating(char t, int r) {
        for (Media m : library)
            if (m.getType() == t && m.getRating() >= r)
                reportWriter.println(m.print());
    }

    private void printTypeWithGenre(char t, String g) {
        for (Media m : library)
            if (m.getType() == t && m.getGenre().equalsIgnoreCase(g))
                reportWriter.println(m.print());
    }

    private void printTotals(String label) {
        long m = library.stream().filter(x -> x.getType() == 'M').count();
        long b = library.stream().filter(x -> x.getType() == 'B').count();
        long s = library.stream().filter(x -> x.getType() == 'S').count();

        reportWriter.println(label);
        reportWriter.println("YOUR MEDIA LIBRARY");
        reportWriter.println("Movies: " + m);
        reportWriter.println("Books: " + b);
        reportWriter.println("Songs: " + s);
        reportWriter.println("Items: " + (m + b + s));
        reportWriter.println();
    }

    private Integer safeInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }
}

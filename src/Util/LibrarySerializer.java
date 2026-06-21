package Util;

import Exception.InvalidFileFormatException;
import Model.Book;
import Model.Roles;
import Model.User;

import java.util.ArrayList;
import java.util.List;

public class LibrarySerializer {

    private LibrarySerializer() {
    }

    private static final String DELIMITER = "|";
    private static final String USERS_HEADER = "[USERS]";
    private static final String BOOKS_HEADER = "[BOOKS]";

    private static String[] splitLine(String line) {
        return line.split("\\|", -1);
    }

    private static String join(String... fields) {
        return String.join(DELIMITER, fields);
    }

    private static String clean(String field) {
        if (field == null) {
            field = "";
        }
        if (field.contains(DELIMITER) || field.contains("\n")) {
            throw new InvalidFileFormatException("Field cannot contain the reserved '" + DELIMITER + "' delimiter or a line break: " + field);
        }
        return field;
    }

    public static List<String> toLines(List<User> users, List<Book> books) {
        List<String> lines = new ArrayList<>();

        lines.add(USERS_HEADER);
        for (User u : users) {
            lines.add(join(
                    clean(u.getUserName()),
                    clean(u.getPassword()),
                    u.getRole().name()
            ));
        }

        lines.add(BOOKS_HEADER);
        for (Book b : books) {
            lines.add(join(
                    String.valueOf(b.getUniqueId()),
                    clean(b.getTitle()),
                    clean(b.getAuthor()),
                    clean(b.getGenre()),
                    String.valueOf(b.getYear()),
                    String.valueOf(b.getRating()),
                    clean(b.getKeyWords()),
                    clean(b.getShortDescription())
            ));
        }

        return lines;
    }

    public static LibraryData parse(List<String> lines) {
        List<User> users = new ArrayList<>();
        List<Book> books = new ArrayList<>();
        String section = null;

        for (String line : lines) {
            if (line.equals(USERS_HEADER) || line.equals(BOOKS_HEADER)) {
                section = line;
                continue;
            }
            if (line.isBlank()) {
                continue;
            }
            if (section == null) {
                throw new InvalidFileFormatException("Record found before any section header: " + line);
            }

            if (section.equals(USERS_HEADER)) {
                users.add(parseUser(line));
            } else {
                books.add(parseBook(line));
            }
        }

        return new LibraryData(users, books);
    }

    private static User parseUser(String line) {
        String[] cols = splitLine(line);

        if (cols.length != 3) {
            throw new InvalidFileFormatException("A user line must have 3 fields, found " + cols.length + ": " + line);
        }

        String username = cols[0];
        String password = cols[1];

        Roles role;
        try {
            role = Roles.valueOf(cols[2]);
        } catch (IllegalArgumentException e) {
            throw new InvalidFileFormatException("Unknown role '" + cols[2] + "' in line: " + line);
        }

        return new User(username, password, role);
    }

    private static Book parseBook(String line) {
        String[] cols = splitLine(line);
        if (cols.length != 8) {
            throw new InvalidFileFormatException("A book line must have 8 fields, found " + cols.length + ": " + line);
        }

        String title = cols[1];
        String author = cols[2];
        String genre = cols[3];
        String keywords = cols[6];
        String description = cols[7];
        int id;
        float rating;
        int year;
        try {
            id = Integer.parseInt(cols[0]);
            year = Integer.parseInt(cols[4]);
            rating = Float.parseFloat(cols[5]);
        } catch (NumberFormatException e) {
            throw new InvalidFileFormatException("A book line has a non-numeric id, year, or rating: " + line);
        }
        return new Book(cols[2], cols[1], cols[3], cols[7], year, cols[6], rating, id);
    }
}

package Util;

import Model.Book;

import java.util.ArrayList;
import java.util.List;

public class SearchUtil {

    private SearchUtil() {
    }

    public static List<Book> find (List<Book> books, String option, String value) {
    List<Book> result = new ArrayList<>();
    String needle = value.toLowerCase();
    for (Book b : books) {
        String field;
        switch (option) {
            case "title":
                field = b.getTitle();
                break;
            case "author":
                field = b.getAuthor();
                break;
            case "tag":
                field = b.getKeyWords();
                break;
            default:
                throw new IllegalArgumentException("Unknown search option: " + option);
        }
        if (field.toLowerCase().contains(needle)) {
            result.add(b);
        }
    }
    return result;
}
}

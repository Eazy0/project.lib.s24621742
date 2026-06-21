package Util;

import Model.Book;
import Model.User;

import java.util.List;

public class LibraryData {

    private final List<User> users;
    private final List<Book> books;

    public LibraryData(List<User> users, List<Book> books) {
        this.users = users;
        this.books = books;
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Book> getBooks() {
        return books;
    }
}

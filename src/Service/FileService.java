package Service;

import Exception.FileAccessException;
import Model.Book;
import Model.Roles;
import Model.User;
import Repository.BookRepository;
import Repository.UserRepository;
import Util.LibraryData;
import Util.LibrarySerializer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class FileService {

    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "i<3Java";

    private final BookRepository books;
    private final UserRepository users;

    private String currentFile;

    public FileService(UserRepository users, BookRepository books) {
        this.users = users;
        this.books = books;
        this.currentFile = null;
    }

    public boolean isOpen() {
        return currentFile != null;
    }

    public String getOpenFileName() {
        return currentFile == null ? null : new File(currentFile).getName();
    }

    public void open(String path) {
        File f = new File(path);

        if (f.exists()) {
            List<String> lines = readAllLines(f);
            LibraryData data = LibrarySerializer.parse(lines);
            load(data);
        } else {
            createEmptyFile(f);
            clearAll();
        }

        seedDefaultAdminIfEmpty();
        currentFile = path;
    }

    public void close() {
        requireOpen();
        clearAll();
        currentFile = null;
    }

    public void save() {
        requireOpen();
        List<String> lines = LibrarySerializer.toLines(users.findAll(), books.findAll());
        writeAllLines(new File(currentFile), lines);
    }

    public void saveAs(String path) {
        requireOpen();
        List<String> lines = LibrarySerializer.toLines(users.findAll(), books.findAll());
        writeAllLines(new File(path), lines);
        currentFile = path;
    }

    private void load(LibraryData data) {
        clearAll();
        for (User u : data.getUsers()) users.add(u);
        for (Book b : data.getBooks()) books.add(b);
    }

    private void clearAll() {
        users.clear();
        books.clear();
    }

    private void seedDefaultAdminIfEmpty() {
        if (users.findAll().isEmpty()) {
            users.add(new User(DEFAULT_ADMIN_USERNAME, DEFAULT_ADMIN_PASSWORD, Roles.ADMIN));
        }
    }

    private void requireOpen() {
        if (!isOpen()) {
            throw new IllegalStateException("No file is currently open.");
        }
    }

    private List<String> readAllLines(File f) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new FileAccessException("Could not read file: " + f.getPath(), e);
        }
        return lines;
    }

    private void writeAllLines(File f, List<String> lines) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(f))) {
            for (String line : lines) {
                writer.println(line);
            }
        } catch (IOException e) {
            throw new FileAccessException("Could not write file: " + f.getPath(), e);
        }
    }

    private void createEmptyFile(File f) {
        try {
            File parent = f.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            f.createNewFile();
        } catch (IOException e) {
            throw new FileAccessException("Could not create file: " + f.getPath(), e);
        }
    }
}

package App;

import Exception.AccessDeniedException;
import Exception.AuthenticationException;
import Exception.InvalidFileFormatException;
import Model.Book;
import Model.Roles;
import Model.User;
import Service.AuthService;
import Service.BookService;
import Service.FileService;
import Service.UserService;
import Util.ConsoleIO;

import java.io.File;
import java.util.List;

public class Application {

    private final ConsoleIO io;
    private final FileService fileService;
    private final AuthService authService;
    private final BookService bookService;
    private final UserService userService;

    private boolean running = true;

    public Application(ConsoleIO io, FileService fileService, AuthService authService, BookService bookService, UserService userService) {
        this.io = io;
        this.fileService = fileService;
        this.authService = authService;
        this.bookService = bookService;
        this.userService = userService;
    }

    public void run() {
        io.println("Type 'help' for the list of commands.");
        while (running) {
            String line = io.readLine("> ");
            if (line == null) {
                break;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                handle(line);
            } catch (InvalidFileFormatException e) {
                io.println("Invalid file format: " + e.getMessage());
                running = false;
            } catch (RuntimeException e) {
                io.println(e.getMessage());
            }
        }
    }

    private void handle(String line) {
        String[] tokens = line.split("\\s+");

        String command;
        int argStart;

        if (tokens[0].equals("books") || tokens[0].equals("users")) {
            if (tokens.length < 2) {
                throw new IllegalArgumentException("Incomplete command: " + tokens[0]);
            }
            command = tokens[0] + " " + tokens[1];
            argStart = 2;
        } else if (tokens[0].equals("save") && tokens.length >= 2 && tokens[1].equals("as")) {
            command = "save as";
            argStart = 2;
        } else {
            command = tokens[0];
            argStart = 1;
        }

        String args = joinFrom(tokens, argStart);

        if (!command.equals("open") && !command.equals("help") && !command.equals("exit")) {
            if (!fileService.isOpen()) {
                throw new IllegalStateException("No file is open. Use 'open <file>' first.");
            }
        }

        switch (command) {
            case "open":         handleOpen(args); break;
            case "close":        handleClose(); break;
            case "save":         handleSave(); break;
            case "save as":      handleSaveAs(args); break;
            case "help":         handleHelp(); break;
            case "login":        handleLogin(); break;
            case "logout":       handleLogout(); break;
            case "exit":         io.println("Exiting the program..."); running = false; break;
            case "books all":    handleBooksAll(); break;
            case "books find":   handleBooksFind(args); break;
            case "books sort":   handleBooksSort(args); break;
            case "books info":   handleBooksView(args); break;
            case "books view":   handleBooksView(args); break;
            case "books add":    handleBooksAdd(); break;
            case "books remove": handleBooksRemove(args); break;
            case "users add":    handleUsersAdd(args); break;
            case "users remove": handleUsersRemove(args); break;
            default:             io.println("Unknown command: " + command);
        }
    }

    private String joinFrom(String[] tokens, int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < tokens.length; i++) {
            if (i > start) {
                sb.append(" ");
            }
            sb.append(tokens[i]);
        }
        return sb.toString();
    }

    private void handleOpen(String path) {
        if (path.isEmpty()) {
            throw new IllegalArgumentException("Usage: open <file>");
        }
        fileService.open(path);
        io.println("Successfully opened " + new File(path).getName());
    }

    private void handleClose() {
        String name = fileService.getOpenFileName();
        fileService.close();
        io.println("Successfully closed " + name);
    }

    private void handleSave() {
        String name = fileService.getOpenFileName();
        fileService.save();
        io.println("Successfully saved " + name);
    }

    private void handleSaveAs(String path) {
        if (path.isEmpty()) {
            throw new IllegalArgumentException("Usage: save as <file>");
        }
        fileService.saveAs(path);
        io.println("Successfully saved " + new File(path).getName());
    }

    private void handleHelp() {
        StringBuilder sb = new StringBuilder();
        sb.append("Available commands:\n");
        sb.append("  open <file>                 - open or create a file\n");
        sb.append("  close                       - close the current file\n");
        sb.append("  save                        - save changes\n");
        sb.append("  save as <file>              - save to a new file\n");
        sb.append("  login                       - log in\n");
        sb.append("  logout                      - log out\n");
        sb.append("  books all                   - list all books\n");
        sb.append("  books find <opt> <value>    - find by title, author or tag\n");
        sb.append("  books sort <opt> [asc|desc] - sort by title, author, year or rating\n");
        sb.append("  books info <id>             - show detailed info for one book\n");
        sb.append("  books view <id>             - same as books info\n");
        sb.append("  books add                   - add a book (admin)\n");
        sb.append("  books remove <id>           - remove a book (admin)\n");
        sb.append("  users add <user> <password> - add a user (admin)\n");
        sb.append("  users remove <username>     - remove a user (admin)\n");
        sb.append("  help                        - show this help\n");
        sb.append("  exit                        - quit");
        io.println(sb.toString());
    }

    private void handleLogin() {
        String username = io.readLine("Username: ");
        String password = io.readPassword("Password: ");
        authService.login(username, password);
        io.println("Welcome, " + username + "!");
    }

    private void handleLogout() {
        if (!authService.isLoggedIn()) {
            throw new AuthenticationException("You are not logged in.");
        }
        authService.logout();
        io.println("Logged out.");
    }

    private void handleBooksAll() {
        List<Book> books = bookService.listAll();
        if (books.isEmpty()) {
            io.println("No books.");
            return;
        }
        for (Book b : books) {
            io.println(formatBookShort(b));
        }
    }

    private void handleBooksFind(String args) {
        String[] parts = args.split("\\s+", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("Usage: books find <title|author|tag> <value>");
        }
        List<Book> results = bookService.find(parts[0], parts[1]);
        if (results.isEmpty()) {
            io.println("No matching books.");
            return;
        }
        for (Book b : results) {
            io.println(formatBook(b));
        }
    }

    private void handleBooksSort(String args) {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("Usage: books sort <title|author|year|rating> [asc|desc]");
        }
        String[] parts = args.split("\\s+");
        boolean ascending = true;
        if (parts.length >= 2 && parts[1].equalsIgnoreCase("desc")) {
            ascending = false;
        }
        List<Book> sorted = bookService.sort(parts[0], ascending);
        for (Book b : sorted) {
            io.println(formatBook(b));
        }
    }

    private void handleBooksView(String args) {
        int id = parseInt(args, "id");
        Book book = bookService.getByID(id);
        io.println(formatBook(book));
        io.println("Description: " + book.getShortDescription());
    }

    private void handleBooksAdd() {
        requireAdmin();
        String title = io.readLine("Title: ");
        String author = io.readLine("Author: ");
        String genre = io.readLine("Genre: ");
        String description = io.readLine("Description: ");
        int year = parseInt(io.readLine("Year: "), "year");
        float rating = parseFloat(io.readLine("Rating: "), "rating");
        String keywords = io.readLine("Keywords: ");
        int id = bookService.add(author, title, genre, description, year, keywords, rating);
        io.println("Book added with id " + id + ".");
    }

    private void handleBooksRemove(String args) {
        int id = parseInt(args, "id");
        bookService.remove(id);
        io.println("Book " + id + " removed.");
    }

    private void handleUsersAdd(String args) {
        String[] parts = args.split("\\s+", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("Usage: users add <username> <password>");
        }
        userService.add(new User(parts[0], parts[1], Roles.USER));
        io.println("User \"" + parts[0] + "\" added.");
    }

    private void handleUsersRemove(String args) {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("Usage: users remove <username>");
        }
        userService.remove(args);
        io.println("User \"" + args + "\" removed.");
    }

    private void requireAdmin() {
        if (!authService.isAdmin()) {
            throw new AccessDeniedException("Admin rights required.");
        }
    }

    private int parseInt(String s, String field) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + field + ": " + s);
        }
    }

    private float parseFloat(String s, String field) {
        try {
            return Float.parseFloat(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + field + ": " + s);
        }
    }

    private String formatBookShort(Book b) {
        StringBuilder sb = new StringBuilder();
        sb.append(b.getTitle());
        sb.append(", ").append(b.getAuthor());
        sb.append(", ").append(b.getGenre());
        sb.append(", #").append(b.getUniqueId());
        return sb.toString();
    }

    private String formatBook(Book b) {
        StringBuilder sb = new StringBuilder();
        sb.append("#").append(b.getUniqueId());
        sb.append(" \"").append(b.getTitle()).append("\"");
        sb.append(" by ").append(b.getAuthor());
        sb.append(" [").append(b.getGenre()).append("]");
        sb.append(" (").append(b.getYear()).append(")");
        sb.append(" rating ").append(b.getRating());
        sb.append(" tags: ").append(b.getKeyWords());
        return sb.toString();
    }
}

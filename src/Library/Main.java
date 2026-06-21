package Library;

import App.Application;
import Repository.BookRepository;
import Repository.UserRepository;
import Service.AuthService;
import Service.BookService;
import Service.FileService;
import Service.UserService;
import Util.ConsoleIO;

public class Main {

    private Main() {
    }

    public static void main(String[] args) {
        UserRepository userRepository = new UserRepository();
        BookRepository bookRepository = new BookRepository();

        AuthService authService = new AuthService(userRepository);
        BookService bookService = new BookService(authService, bookRepository);
        UserService userService = new UserService(authService, userRepository);
        FileService fileService = new FileService(userRepository, bookRepository);

        ConsoleIO io = new ConsoleIO();

        Application app = new Application(io, fileService, authService, bookService, userService);
        app.run();
    }
}

package Util;

import java.io.Console;
import java.util.Scanner;

public class ConsoleIO {

    private final Scanner scanner = new Scanner(System.in);

    public ConsoleIO() {
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    public void print(String message) {
        System.out.print(message);
    }

    public void println(String message) {
        System.out.println(message);
    }

    public String readPassword(String prompt) {
        Console console = System.console();
        if (console == null) {
            return readLine(prompt);
        }
        char[] chars = console.readPassword(prompt);
        String password = new String(chars);
        for (int i = 0; i < chars.length; i++) {
            System.out.print('*');
        }
        System.out.println();
        return password;
    }
    }

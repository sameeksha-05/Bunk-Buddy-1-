package com.attend.menu;

import com.attend.auth.UserManager;
import com.attend.exception.InputValidator;
import com.attend.exception.InvalidPeriodException;
import com.attend.tracker.AttendanceRecord;
import com.attend.tracker.AttendanceService;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Scanner;

// Switch-driven menu that uses the same data as the website
public class ConsoleMenu {
    private final UserManager users;
    private final Scanner in = new Scanner(System.in);
    private AttendanceService service;

    public ConsoleMenu(UserManager users) {
        this.users = users;
    }

    public void run() {
        try {
            boolean running = true;
            while (running) {
                showOptions();
                running = handle(in.nextLine().trim());
            }
        } catch (NoSuchElementException e) {
            System.out.println("Console menu closed. The website is still running.");
        }
    }

    private void showOptions() {
        System.out.println("\n--- BUNK BUDDY MENU ---");
        System.out.println("1.Login  2.Sign up  3.View attendance  4.View day");
        System.out.println("5.Mark class  6.Starting count  7.Add subject  8.Delete subject  0.Exit");
        System.out.print("Choice: ");
    }

    // Returns false when the user chooses to exit
    private boolean handle(String choice) {
        try {
            switch (choice) {
                case "1" -> signIn(false);
                case "2" -> signIn(true);
                case "3" -> System.out.print(current().report());
                case "4" -> viewDay();
                case "5" -> mark();
                case "6" -> startCount();
                case "7" -> addSubject();
                case "8" -> {
                    current().deleteSubject(ask("Subject name").toUpperCase());
                    System.out.println("Subject deleted");
                }
                case "0" -> {
                    return false;
                }
                default -> System.out.println("Choose a number from the menu");
            }
        } catch (NumberFormatException e) {
            System.out.println("Enter a valid number");
        } catch (InvalidPeriodException | IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
        return true;
    }

    private void signIn(boolean isNew) throws IOException {
        String name = ask("Username");
        String password = ask("Password");
        String token = isNew ? users.register(name, password) : users.login(name, password);
        service = users.serviceFor(users.userFor(token));
        System.out.println("Logged in");
    }

    private LocalDate askDate() {
        String text = ask("Date (YYYY-MM-DD, Enter for today)");
        return text.isEmpty() ? LocalDate.now() : InputValidator.parseDate(text);
    }

    // Only Saturdays need this: which weekday's timetable they follow
    private int askFollow(LocalDate date) {
        if (date.getDayOfWeek() != DayOfWeek.SATURDAY) return 0;
        return Integer.parseInt(ask("Saturday follows (1=Mon to 5=Fri)")) - 1;
    }

    private void viewDay() throws InvalidPeriodException {
        AttendanceService active = current();
        LocalDate date = askDate();
        System.out.print(active.dayReport(date, askFollow(date)));
    }

    private void mark() throws InvalidPeriodException, IOException {
        AttendanceService active = current();
        LocalDate date = askDate();
        int follow = askFollow(date);
        System.out.print(active.dayReport(date, follow));
        AttendanceRecord record = AttendanceRecord.parse(ask("Enter like 3,PRESENT"));
        System.out.println(active.mark(date, record.getPeriod(), record.getStatus(), follow));
    }

    private void startCount() throws IOException {
        AttendanceService active = current();
        String name = ask("Subject name").toUpperCase();
        int attended = Integer.parseInt(ask("Classes attended so far"));
        int total = Integer.parseInt(ask("Total classes held so far"));
        active.setStart(name, attended, total);
        System.out.println("Starting count saved");
    }

    private void addSubject() throws IOException {
        AttendanceService active = current();
        String name = ask("Subject name");
        boolean lab = ask("Has a lab? (y/n)").equalsIgnoreCase("y");
        active.addSubject(name, lab);
        System.out.println("Subject added");
    }

    private AttendanceService current() {
        if (service == null) throw new IllegalStateException("Log in first (option 1 or 2)");
        return service;
    }

    private String ask(String question) {
        System.out.print(question + ": ");
        return in.nextLine().trim();
    }
}

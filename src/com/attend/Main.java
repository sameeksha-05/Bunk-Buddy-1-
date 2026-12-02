package com.attend;

import com.attend.auth.UserManager;
import com.attend.menu.ConsoleMenu;
import com.attend.server.WebServer;
import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        UserManager users = new UserManager(Path.of("data"));
        WebServer server = new WebServer(users, 8080);
        server.start();
        System.out.println("Bunk Buddy is running at http://localhost:8080");
        new ConsoleMenu(users).run();
        // Reached when 0 is chosen, or when there is no console input
        if (System.console() != null) System.exit(0);
    }
}

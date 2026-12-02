package com.attend.auth;

import com.attend.tracker.AttendanceService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Sign up, login and sessions. Each user has separate attendance data.
public class UserManager {
    private final Path folder;
    private final Map<String, String[]> users = new HashMap<>();      // name -> salt, hash
    private final Map<String, String> sessions = new HashMap<>();     // token -> name
    private final Map<String, AttendanceService> services = new HashMap<>();

    public UserManager(Path folder) throws IOException {
        this.folder = folder;
        Path file = folder.resolve("users.csv");
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split(";");
                if (p.length == 3) users.put(p[0], new String[] {p[1], p[2]});
            }
        }
    }

    public synchronized String register(String username, String password) throws IOException {
        String name = clean(username);
        if (!name.matches("[a-z0-9_]{3,15}"))
            throw new IllegalArgumentException("Username: 3 to 15 letters, numbers or _");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password needs at least 6 characters");
        if (users.containsKey(name))
            throw new IllegalArgumentException("Username is already taken");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltText = Base64.getEncoder().encodeToString(salt);
        String hash = hash(password, salt);
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("users.csv"), name + ";" + saltText + ";" + hash + "\n",
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        users.put(name, new String[] {saltText, hash});
        return startSession(name);
    }

    public synchronized String login(String username, String password) {
        String name = clean(username);
        String[] saved = users.get(name);
        if (saved == null || password == null || !MessageDigest.isEqual(
                saved[1].getBytes(StandardCharsets.UTF_8),
                hash(password, Base64.getDecoder().decode(saved[0])).getBytes(StandardCharsets.UTF_8)))
            throw new IllegalArgumentException("Wrong username or password");
        return startSession(name);
    }

    public synchronized void logout(String token) {
        sessions.remove(token);
    }

    // Returns null if not logged in
    public synchronized String userFor(String token) {
        return sessions.get(token);
    }

    public synchronized AttendanceService serviceFor(String name) throws IOException {
        AttendanceService service = services.get(name);
        if (service == null) {
            service = new AttendanceService(folder.resolve("attendance-" + name + ".csv"));
            services.put(name, service);
        }
        return service;
    }

    private String startSession(String name) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, name);
        return token;
    }

    private String clean(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    // Passwords are never saved as plain text
    private String hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 100_000, 256);
            byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(key);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}

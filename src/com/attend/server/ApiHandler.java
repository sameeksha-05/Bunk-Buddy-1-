package com.attend.server;

import com.attend.auth.UserManager;
import com.attend.exception.InputValidator;
import com.attend.exception.InvalidPeriodException;
import com.attend.subject.AttendanceStatus;
import com.attend.tracker.AttendanceService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Connects the web page to the Java classes
public class ApiHandler implements HttpHandler {
    private final UserManager users;

    public ApiHandler(UserManager users) {
        this.users = users;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        boolean post = exchange.getRequestMethod().equals("POST");
        try {
            Map<String, String> form = readForm(exchange);
            if (post && (path.equals("/api/login") || path.equals("/api/register"))) {
                String name = form.get("username");
                String password = form.get("password");
                String token = path.equals("/api/login")
                        ? users.login(name, password) : users.register(name, password);
                setCookie(exchange, token, "");
                send(exchange, 200, "{\"message\":\"Welcome\"}");
                return;
            }
            String token = readToken(exchange);
            String user = users.userFor(token);
            if (user == null) {
                send(exchange, 401, "{\"error\":\"Please log in\"}");
                return;
            }
            if (post && path.equals("/api/logout")) {
                users.logout(token);
                setCookie(exchange, "", "; Max-Age=0");
                send(exchange, 200, "{\"message\":\"Logged out\"}");
                return;
            }
            AttendanceService service = users.serviceFor(user);
            String result;
            if (!post && path.equals("/api/data")) {
                result = "{\"user\":\"" + user + "\"," + service.toJson().substring(1);
            } else if (!post && path.equals("/api/day")) {
                result = service.dayJson(InputValidator.parseDate(value(form, "date")),
                        follow(form));
            } else if (post && path.equals("/api/mark")) {
                LocalDate date = InputValidator.parseDate(value(form, "date"));
                AttendanceStatus status = AttendanceStatus.valueOf(value(form, "status"));
                String message = service.mark(date, number(form, "period"), status,
                        follow(form));
                result = "{\"message\":\"" + escape(message) + "\"}";
            } else if (post && path.equals("/api/start")) {
                service.setStart(value(form, "subject"), number(form, "attended"),
                        number(form, "total"));
                result = "{\"message\":\"Starting count saved\"}";
            } else if (post && path.equals("/api/subject")) {
                service.addSubject(value(form, "name"), Boolean.parseBoolean(form.get("lab")));
                result = "{\"message\":\"Subject added\"}";
            } else if (post && path.equals("/api/delete")) {
                service.deleteSubject(value(form, "name"));
                result = "{\"message\":\"Subject deleted\"}";
            } else if (post && path.equals("/api/whatif")) {
                double percent = service.whatIf(value(form, "subject"),
                        number(form, "attend"), number(form, "miss"));
                result = String.format(Locale.ROOT, "{\"percent\":%.2f}", percent);
            } else if (post && path.equals("/api/reset")) {
                service.reset();
                result = "{\"message\":\"All data cleared\"}";
            } else {
                send(exchange, 404, "{\"error\":\"Not found\"}");
                return;
            }
            send(exchange, 200, result);
        } catch (NumberFormatException e) {
            send(exchange, 400, "{\"error\":\"Enter a valid number\"}");
        } catch (InvalidPeriodException | IllegalArgumentException e) {
            send(exchange, 400, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            send(exchange, 500, "{\"error\":\"Server error\"}");
        }
    }

    private void setCookie(HttpExchange exchange, String token, String extra) {
        exchange.getResponseHeaders().add("Set-Cookie",
                "session=" + token + "; Path=/; HttpOnly; SameSite=Strict" + extra);
    }

    private String readToken(HttpExchange exchange) {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies == null) return "";
        for (String cookie : cookies.split(";")) {
            String c = cookie.trim();
            if (c.startsWith("session=")) return c.substring(8);
        }
        return "";
    }

    // Reads values from both the address (?date=...) and the form body
    private Map<String, String> readForm(HttpExchange exchange) throws IOException {
        Map<String, String> form = new HashMap<>();
        parse(exchange.getRequestURI().getRawQuery(), form);
        parse(new String(exchange.getRequestBody().readNBytes(2000), StandardCharsets.UTF_8), form);
        return form;
    }

    private void parse(String text, Map<String, String> form) {
        if (text == null) return;
        for (String pair : text.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                form.put(parts[0], URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
    }

    private String value(Map<String, String> form, String key) {
        String v = form.get(key);
        if (v == null || v.isBlank() || v.contains(";") || v.contains("\n"))
            throw new IllegalArgumentException("Missing or invalid " + key);
        return v.trim();
    }

    private int number(Map<String, String> form, String key) {
        return Integer.parseInt(value(form, key));
    }

    // Which weekday a Saturday follows; 0 (Monday) if not sent
    private int follow(Map<String, String> form) {
        return form.containsKey("follow") ? number(form, "follow") : 0;
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", " ").replace("\r", " ").replace("\t", " ");
    }

    private void send(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}

package com.attend.tracker;

import com.attend.alert.AlertBoard;
import com.attend.alert.StudentAlertThread;
import com.attend.exception.InputValidator;
import com.attend.exception.InvalidPeriodException;
import com.attend.subject.AttendanceStatus;
import com.attend.subject.CourseComponent;
import com.attend.subject.IntegratedCourse;
import com.attend.subject.TheoryCourse;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class AttendanceService {
    private final Map<String, CourseComponent> courses = new LinkedHashMap<>();
    private final Map<String, int[]> starts = new HashMap<>(); // attended, total before the app
    private final AttendanceRegister register = new AttendanceRegister();
    private final DataStore store;

    public AttendanceService(Path file) throws IOException {
        store = new DataStore(file);
        addDefaults();
        for (String line : store.load()) replay(line);
    }

    private void addDefaults() {
        courses.put("JAVA", new IntegratedCourse("JAVA"));
        courses.put("MATHS", new TheoryCourse("MATHS"));
        courses.put("DDCO", new TheoryCourse("DDCO"));
        courses.put("OS", new TheoryCourse("OS"));
        courses.put("DSA", new IntegratedCourse("DSA"));
        courses.put("EXCEL", new IntegratedCourse("EXCEL"));
        courses.put("NSS", new TheoryCourse("NSS"));
        courses.put("PLACEMENT", new TheoryCourse("PLACEMENT"));
    }

    private void replay(String line) {
        try {
            String[] p = line.split(";");
            switch (p[0]) {
                case "SUBJECT" -> createSubject(p[1], Boolean.parseBoolean(p[2]));
                case "DELETE" -> removeSubject(p[1]);
                case "START" -> startCounts(p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                case "MARK" -> apply(LocalDate.parse(p[1]), Integer.parseInt(p[2]),
                        AttendanceStatus.valueOf(p[3]), Integer.parseInt(p[4]));
                default -> System.out.println("Skipped saved line: " + line);
            }
        } catch (Exception e) {
            System.out.println("Skipped saved line: " + line);
        }
    }

    public synchronized void addSubject(String name, boolean hasLab) throws IOException {
        String clean = createSubject(name, hasLab);
        store.append("SUBJECT;" + clean + ";" + hasLab);
    }

    private String createSubject(String name, boolean hasLab) {
        String clean = name == null ? "" : name.trim().toUpperCase(Locale.ROOT);
        if (!clean.matches("[A-Z0-9][A-Z0-9 ]{0,14}"))
            throw new IllegalArgumentException("Subject name: 1 to 15 letters or numbers");
        if (courses.containsKey(clean))
            throw new IllegalArgumentException(clean + " already exists");
        courses.put(clean, hasLab ? new IntegratedCourse(clean) : new TheoryCourse(clean));
        return clean;
    }

    public synchronized void deleteSubject(String name) throws IOException {
        removeSubject(name);
        store.append("DELETE;" + name);
    }

    private void removeSubject(String name) {
        find(name);
        courses.remove(name);
        starts.remove(name);
        register.removeSubject(name);
    }

    // Classes held and attended before using the app
    public synchronized void setStart(String name, int attended, int total) throws IOException {
        startCounts(name, attended, total);
        store.append("START;" + name + ";" + attended + ";" + total);
    }

    private void startCounts(String name, int attended, int total) {
        CourseComponent old = find(name);
        if (total < 0 || total > 1000 || attended < 0 || attended > total)
            throw new IllegalArgumentException("Attended must be from 0 to total (max 1000)");
        int[] before = starts.getOrDefault(name, new int[2]);
        int a = old.getAttended() - before[0] + attended;
        int t = old.getTotal() - before[1] + total;
        courses.put(name, old instanceof IntegratedCourse
                ? new IntegratedCourse(name, a, t) : new TheoryCourse(name, a, t));
        starts.put(name, new int[] {attended, total});
    }

    // follow: which weekday a Saturday follows (0 = Monday to 4 = Friday)
    public synchronized String mark(LocalDate date, int period, AttendanceStatus status,
            int follow) throws InvalidPeriodException, IOException {
        InputValidator.checkNotFuture(date);
        String message = apply(date, period, status, follow);
        store.append("MARK;" + date + ";" + period + ";" + status + ";" + follow);
        return message;
    }

    private String apply(LocalDate date, int period, AttendanceStatus status, int follow)
            throws InvalidPeriodException {
        String slot = Timetable.slot(date, period, follow);
        String name = Timetable.subjectOf(slot);
        CourseComponent course = courses.get(name);
        if (course == null)
            throw new InvalidPeriodException(name + " is not counted in attendance");
        AlertBoard board = new AlertBoard();
        StudentAlertThread student = new StudentAlertThread(board);
        FacultyUpdateThread faculty = new FacultyUpdateThread(register, course, date,
                period, status, Timetable.isLab(slot), board);
        student.start();
        faculty.start();
        try {
            faculty.join();
            student.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted");
        }
        if (faculty.getError() != null) throw faculty.getError();
        return student.getMessage();
    }

    private CourseComponent find(String name) {
        CourseComponent course = courses.get(name);
        if (course == null) throw new IllegalArgumentException("Unknown subject: " + name);
        return course;
    }

    // What happens if the next classes are attended or missed
    public synchronized double whatIf(String subject, int attend, int miss) {
        CourseComponent c = find(subject);
        if (attend < 0 || miss < 0 || attend > 200 || miss > 200)
            throw new IllegalArgumentException("Enter numbers from 0 to 200");
        int total = c.getTotal() + attend + miss;
        return total == 0 ? 100 : (c.getAttended() + attend) * 100.0 / total;
    }

    public synchronized void reset() throws IOException {
        store.clear();
        courses.clear();
        starts.clear();
        register.clear();
        addDefaults();
    }

    // Text version of the dashboard for the console menu
    public synchronized String report() {
        StringBuilder text = new StringBuilder();
        for (CourseComponent c : courses.values()) {
            Double percent = c.computeAttendancePercent(); // autoboxing
            text.append(c.getName()).append(": ");
            if (c.getTotal() == 0) text.append("no data");
            else text.append(String.format(Locale.ROOT, "%.2f%% (%d/%d) %s",
                    percent, c.getAttended(), c.getTotal(), c.getState()));
            text.append('\n');
        }
        return text.length() == 0 ? "No subjects\n" : text.toString();
    }

    // Text list of one day's classes for the console menu
    public synchronized String dayReport(LocalDate date, int follow)
            throws InvalidPeriodException {
        StringBuilder text = new StringBuilder(register.new DaySummary(date).describe());
        text.append('\n');
        for (int p = 1; p <= Timetable.PERIODS; p++) {
            String slot = Timetable.slot(date, p, follow);
            String name = Timetable.subjectOf(slot);
            text.append("P").append(p).append(" ").append(name)
                .append(Timetable.isLab(slot) ? " (lab)" : "")
                .append(courses.containsKey(name) ? "" : " (not counted)").append('\n');
        }
        return text.toString();
    }

    // JSON list of one day's classes for the website
    public synchronized String dayJson(LocalDate date, int follow)
            throws InvalidPeriodException {
        StringBuilder json = new StringBuilder("{\"date\":\"" + date + "\",\"slots\":[");
        for (int p = 1; p <= Timetable.PERIODS; p++) {
            String slot = Timetable.slot(date, p, follow);
            String name = Timetable.subjectOf(slot);
            AttendanceStatus status = register.statusAt(date, p);
            if (p > 1) json.append(',');
            json.append(String.format(Locale.ROOT,
                    "{\"period\":%d,\"subject\":\"%s\",\"lab\":%b,\"counted\":%b,\"status\":%s}",
                    p, name, Timetable.isLab(slot), courses.containsKey(name),
                    status == null ? "null" : "\"" + status + "\""));
        }
        return json.append("]}").toString();
    }

    public synchronized String toJson() {
        StringBuilder json = new StringBuilder("{\"courses\":[");
        boolean first = true;
        for (CourseComponent c : courses.values()) {
            int miss = BunkCalculator.classesCanMiss(c.getAttended(), c.getTotal());
            int need = BunkCalculator.classesNeeded(c.getAttended(), c.getTotal());
            String state = c.getTotal() == 0 ? "NO DATA" : c.getState();
            if (!first) json.append(',');
            first = false;
            json.append(String.format(Locale.ROOT,
                    "{\"name\":\"%s\",\"lab\":%b,\"attended\":%d,\"total\":%d,"
                    + "\"percent\":%.2f,\"canMiss\":%d,\"needed\":%d,\"state\":\"%s\"}",
                    c.getName(), c instanceof IntegratedCourse, c.getAttended(), c.getTotal(),
                    c.computeAttendancePercent(), miss, need, state));
        }
        return json.append("]}").toString();
    }
}

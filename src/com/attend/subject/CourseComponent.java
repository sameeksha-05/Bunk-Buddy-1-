package com.attend.subject;

public abstract class CourseComponent implements Trackable {
    protected String name;
    protected int attended, total;

    // Overloaded constructors
    public CourseComponent(String name) {
        this(name, 0, 0);
    }

    public CourseComponent(String name, int attended, int total) {
        if (attended < 0 || attended > total)
            throw new IllegalArgumentException("Attended must be between 0 and total");
        this.name = name;
        this.attended = attended;
        this.total = total;
    }

    public String getName() { return name; }
    public int getAttended() { return attended; }
    public int getTotal() { return total; }

    @Override
    public synchronized void markAttendance(boolean present) {
        total++;
        if (present) attended++;
    }
}

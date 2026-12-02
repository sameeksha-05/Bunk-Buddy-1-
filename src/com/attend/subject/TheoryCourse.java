package com.attend.subject;

public class TheoryCourse extends CourseComponent {
    public TheoryCourse(String name) {
        super(name);
    }

    public TheoryCourse(String name, int attended, int total) {
        super(name, attended, total);
    }

    @Override
    public double computeAttendancePercent() {
        return total == 0 ? 100 : attended * 100.0 / total;
    }
}

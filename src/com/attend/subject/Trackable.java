package com.attend.subject;

public interface Trackable {
    double MINIMUM = 75;
    double COMFORT = 85;

    void markAttendance(boolean present);
    double computeAttendancePercent();

    // default method: every course gets this behaviour
    default String getState() {
        return zone(computeAttendancePercent());
    }

    // static method: called as Trackable.isShortage(...)
    static boolean isShortage(Double percent) {
        return percent < MINIMUM;
    }

    // private method: helper used only inside this interface
    private String zone(double percent) {
        if (isShortage(percent)) return "SHORTAGE";
        return percent < COMFORT ? "RISKY" : "SAFE";
    }
}

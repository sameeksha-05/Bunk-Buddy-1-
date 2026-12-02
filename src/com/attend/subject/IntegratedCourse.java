package com.attend.subject;

public class IntegratedCourse extends TheoryCourse {
    private int labAttended, labTotal;

    public IntegratedCourse(String name) {
        super(name);
    }

    public IntegratedCourse(String name, int attended, int total) {
        super(name, attended, total);
    }

    public synchronized void markLab(boolean present) {
        labTotal++;
        if (present) labAttended++;
    }

    @Override
    public int getAttended() { return attended + labAttended; }

    @Override
    public int getTotal() { return total + labTotal; }

    @Override
    public double computeAttendancePercent() {
        int all = getTotal();
        return all == 0 ? 100 : getAttended() * 100.0 / all;
    }
}

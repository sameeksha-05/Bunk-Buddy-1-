package com.attend.alert;

import com.attend.exception.InputValidator;
import com.attend.exception.ShortageWarningException;
import com.attend.subject.CourseComponent;
import com.attend.tracker.BunkCalculator;

public class StudentAlertThread extends Thread {
    private final AlertBoard board;
    private String message = "";

    public StudentAlertThread(AlertBoard board) {
        this.board = board;
    }

    @Override
    public void run() {
        try {
            CourseComponent course;
            while ((course = board.take()) != null) {
                check(course);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void check(CourseComponent c) {
        try {
            InputValidator.checkShortage(c.getName(), c.computeAttendancePercent());
            message = "OK: " + c.getName() + ", you can miss "
                    + BunkCalculator.classesCanMiss(c.getAttended(), c.getTotal()) + " class(es)";
        } catch (ShortageWarningException e) {
            message = "WARNING: " + e.getMessage() + ". Attend the next "
                    + BunkCalculator.classesNeeded(c.getAttended(), c.getTotal()) + " class(es)";
        }
    }

    // Read only after join()
    public String getMessage() { return message; }
}

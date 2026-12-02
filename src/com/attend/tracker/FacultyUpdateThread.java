package com.attend.tracker;

import com.attend.alert.AlertBoard;
import com.attend.exception.InvalidPeriodException;
import com.attend.subject.AttendanceStatus;
import com.attend.subject.CourseComponent;
import com.attend.subject.IntegratedCourse;
import java.time.LocalDate;

public class FacultyUpdateThread extends Thread {
    private final AttendanceRegister register;
    private final CourseComponent course;
    private final LocalDate date;
    private final int period;
    private final AttendanceStatus status;
    private final boolean lab;
    private final AlertBoard board;
    private InvalidPeriodException error;

    public FacultyUpdateThread(AttendanceRegister register, CourseComponent course,
            LocalDate date, int period, AttendanceStatus status, boolean lab,
            AlertBoard board) {
        this.register = register;
        this.course = course;
        this.date = date;
        this.period = period;
        this.status = status;
        this.lab = lab;
        this.board = board;
    }

    @Override
    public void run() {
        try {
            if (lab && !(course instanceof IntegratedCourse))
                throw new InvalidPeriodException(course.getName() + " has no lab");
            register.mark(date, period, course.getName(), status);
            boolean present = status.countsAsPresent();
            if (lab) ((IntegratedCourse) course).markLab(present);
            else course.markAttendance(present);
            board.post(course);
        } catch (InvalidPeriodException e) {
            error = e;
        } finally {
            board.close();
        }
    }

    // Read only after join()
    public InvalidPeriodException getError() { return error; }
}

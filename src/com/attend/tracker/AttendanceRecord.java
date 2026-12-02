package com.attend.tracker;

import com.attend.exception.InputValidator;
import com.attend.exception.InvalidPeriodException;
import com.attend.subject.AttendanceStatus;

public class AttendanceRecord {
    private final AttendanceStatus status;
    private final int period;

    public AttendanceRecord(AttendanceStatus status, int period) {
        this.status = status;
        this.period = period;
    }

    // Converts text such as "3,PRESENT" into a record
    public static AttendanceRecord parse(String input) throws InvalidPeriodException {
        InputValidator.checkFormat(input);
        String[] parts = input.split(",");
        Integer period = Integer.valueOf(parts[0].trim()); // wrapper class
        AttendanceStatus status;
        try {
            status = AttendanceStatus.valueOf(parts[1].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Status: PRESENT, ABSENT, DUTY_LEAVE or MEDICAL");
        }
        InputValidator.checkPeriod(period);
        return new AttendanceRecord(status, period);
    }

    public AttendanceStatus getStatus() { return status; }
    public int getPeriod() { return period; }
}

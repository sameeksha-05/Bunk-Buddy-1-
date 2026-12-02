package com.attend.subject;

public enum AttendanceStatus {
    PRESENT, ABSENT, DUTY_LEAVE, MEDICAL;

    // Assumption: duty and medical leave count as attended
    public boolean countsAsPresent() {
        return this != ABSENT;
    }
}

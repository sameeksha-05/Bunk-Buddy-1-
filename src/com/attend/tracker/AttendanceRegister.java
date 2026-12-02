package com.attend.tracker;

import com.attend.exception.InputValidator;
import com.attend.exception.InvalidPeriodException;
import com.attend.subject.AttendanceStatus;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// Stores one array of 7 periods for every date that has marks
public class AttendanceRegister {
    public static final int PERIODS = Timetable.PERIODS;
    private final Map<LocalDate, AttendanceStatus[]> slots = new HashMap<>();
    private final Map<LocalDate, String[]> subjects = new HashMap<>();

    // period is 1 to 7
    public synchronized void mark(LocalDate date, int period, String subject,
            AttendanceStatus status) throws InvalidPeriodException {
        InputValidator.checkPeriod(period);
        AttendanceStatus[] day = slots.computeIfAbsent(date, d -> new AttendanceStatus[PERIODS]);
        String[] names = subjects.computeIfAbsent(date, d -> new String[PERIODS]);
        if (day[period - 1] != null)
            throw new InvalidPeriodException("Period " + period + " is already marked on " + date);
        day[period - 1] = status;
        names[period - 1] = subject;
    }

    public synchronized AttendanceStatus statusAt(LocalDate date, int period) {
        AttendanceStatus[] day = slots.get(date);
        return day == null ? null : day[period - 1];
    }

    // Frees every slot used by a deleted subject
    public synchronized void removeSubject(String name) {
        for (LocalDate date : slots.keySet()) {
            String[] names = subjects.get(date);
            for (int p = 0; p < PERIODS; p++) {
                if (name.equals(names[p])) {
                    slots.get(date)[p] = null;
                    names[p] = null;
                }
            }
        }
    }

    public synchronized void clear() {
        slots.clear();
        subjects.clear();
    }

    // Inner class: summary of one date
    public class DaySummary {
        private final LocalDate date;

        public DaySummary(LocalDate date) {
            this.date = date;
        }

        public String describe() {
            synchronized (AttendanceRegister.this) {
                StringBuilder text = new StringBuilder(date + ":");
                for (int p = 1; p <= PERIODS; p++) {
                    AttendanceStatus status = statusAt(date, p);
                    text.append(" P").append(p).append("=").append(status == null ? "-" : status);
                }
                return text.toString();
            }
        }
    }
}

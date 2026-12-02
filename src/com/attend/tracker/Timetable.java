package com.attend.tracker;

import com.attend.exception.InputValidator;
import com.attend.exception.InvalidPeriodException;
import java.time.DayOfWeek;
import java.time.LocalDate;

// The real class timetable. Each entry is a subject name; ":LAB" marks a lab period.
public class Timetable {
    public static final int PERIODS = 7;
    public static final String LAB = ":LAB";

    // [day][period], Monday to Friday
    private static final String[][] WEEK = {
        {"PLACEMENT", "PLACEMENT", "JAVA", "DSA", "MATHS", "OS", "DDCO"},
        {"MATHS", "JAVA", "JAVA:LAB", "JAVA:LAB", "DSA", "NSS", "NSS"},
        {"PLACEMENT", "PLACEMENT", "DSA:LAB", "DSA:LAB", "JAVA", "MATHS", "DDCO"},
        {"EXCEL:LAB", "EXCEL:LAB", "MATHS", "JAVA", "DSA", "DDCO", "OS"},
        {"DDCO", "DSA", "OS", "MATHS", "JAVA:LAB", "JAVA:LAB", "TUTORIAL"}
    };

    // period is 1 to 7. On Saturday, periods 1 to 4 follow the weekday chosen
    // in follow (0 = Monday to 4 = Friday) and the rest is the community project.
    public static String slot(LocalDate date, int period, int follow)
            throws InvalidPeriodException {
        InputValidator.checkPeriod(period);
        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SUNDAY)
            throw new InvalidPeriodException("No classes on Sunday");
        if (day == DayOfWeek.SATURDAY) {
            if (follow < 0 || follow > 4)
                throw new InvalidPeriodException("Choose Monday to Friday for Saturday");
            return period <= 4 ? WEEK[follow][period - 1] : "COMMUNITY";
        }
        return WEEK[day.getValue() - 1][period - 1];
    }

    public static boolean isLab(String slot) {
        return slot.endsWith(LAB);
    }

    public static String subjectOf(String slot) {
        return isLab(slot) ? slot.substring(0, slot.length() - LAB.length()) : slot;
    }
}

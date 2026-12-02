package com.attend.exception;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class InputValidator {
    public static void checkPeriod(int period) throws InvalidPeriodException {
        if (period < 1 || period > 7)
            throw new InvalidPeriodException("Period must be 1 to 7");
    }

    public static void checkShortage(String subject, double percent)
            throws ShortageWarningException {
        if (percent < 75)
            throw new ShortageWarningException(subject, percent);
    }

    // Expects two parts, such as 3,PRESENT
    public static void checkFormat(String input) {
        if (input == null || input.split(",").length != 2)
            throw new IllegalArgumentException("Use: 3,PRESENT");
    }

    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date must look like 2026-12-01");
        }
    }

    public static void checkNotFuture(LocalDate date) throws InvalidPeriodException {
        if (date.isAfter(LocalDate.now()))
            throw new InvalidPeriodException("You cannot mark a future date");
    }
}

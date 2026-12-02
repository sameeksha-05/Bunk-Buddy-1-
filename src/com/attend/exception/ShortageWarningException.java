package com.attend.exception;

public class ShortageWarningException extends Exception {
    public ShortageWarningException(String subject, double percent) {
        super(subject + " shortage: " + String.format("%.2f", percent) + "% (minimum 75%)");
    }
}

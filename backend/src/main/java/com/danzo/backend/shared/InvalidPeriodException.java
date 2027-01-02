package com.danzo.backend.shared;

public class InvalidPeriodException extends RuntimeException {
    public InvalidPeriodException() {
        super("From must not be after to");
    }
}

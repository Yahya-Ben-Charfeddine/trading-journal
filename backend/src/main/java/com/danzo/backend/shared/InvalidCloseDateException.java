package com.danzo.backend.shared;

public class InvalidCloseDateException extends RuntimeException {
    public InvalidCloseDateException() {
        super("A trade can't be closed before it was opened");
    }
}

package com.danzo.backend.shared;

public class InvalidStopException extends RuntimeException {
    public InvalidStopException() {
        super("Stop must be below entry for a long and above entry for a short");
    }
}

package com.danzo.backend.shared;

public class SetupAlreadyExistsException extends RuntimeException {
    public SetupAlreadyExistsException() {
        super("Setup already exists");
    }
}

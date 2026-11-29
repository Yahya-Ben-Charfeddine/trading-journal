package com.danzo.backend.shared;

public class EmailAlreadyUsedException extends RuntimeException {
    public EmailAlreadyUsedException() {
        super("email already exists");
    }
}

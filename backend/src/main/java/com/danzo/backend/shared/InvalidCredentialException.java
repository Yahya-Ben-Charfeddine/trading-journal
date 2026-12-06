package com.danzo.backend.shared;

public class InvalidCredentialException extends RuntimeException {
    public InvalidCredentialException() {
        super("Invalid email or password");
    }
}

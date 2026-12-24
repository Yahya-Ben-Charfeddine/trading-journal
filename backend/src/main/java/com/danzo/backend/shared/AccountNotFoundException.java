package com.danzo.backend.shared;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException() {
        super("account not found");
    }
}

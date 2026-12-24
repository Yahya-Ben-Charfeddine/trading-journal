package com.danzo.backend.shared;

public class SetupNotFoundException extends RuntimeException {
    public SetupNotFoundException( ) {
        super("Setup not found");
    }
}

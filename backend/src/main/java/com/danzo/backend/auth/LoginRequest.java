package com.danzo.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "email field cannot be empty!")
        @Email(message = "email format not valid")
        String email,

        @NotBlank(message = "password field cannot be empty!")
        String password
) {
}

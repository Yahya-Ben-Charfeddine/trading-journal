package com.danzo.backend.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "email cannot be blank")
        @Email(message = "must be in email format")
        String email,

        @NotBlank(message = "password cannot be blank")
        @Size(min = 8 , message = "minimum size is 8")
        String password
) {}

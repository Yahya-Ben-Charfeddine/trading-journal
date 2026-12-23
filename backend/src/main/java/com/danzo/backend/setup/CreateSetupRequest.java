package com.danzo.backend.setup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSetupRequest(
        @NotBlank
        @Size(message = "maximum size 50!",max = 50)
        String name
) {
}

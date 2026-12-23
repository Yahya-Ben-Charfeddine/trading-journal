package com.danzo.backend.account;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank
        @Size(message = "maximum size is 100" , max = 100)
        String name,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}" , message = "not valid format!")
        String currency,

        @NotNull
        @Positive(message = "must be greater than 0!")
        Long startingBalanceCents,

        @NotNull
        @DecimalMin("0.01")
        @DecimalMax("100")
        @Digits(integer = 3, fraction = 2)
        BigDecimal maxRiskPct

) {
}

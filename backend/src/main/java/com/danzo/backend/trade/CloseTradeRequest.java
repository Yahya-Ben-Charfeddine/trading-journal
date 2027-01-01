package com.danzo.backend.trade;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

public record CloseTradeRequest(
        @NotNull
        @Positive
        @Digits(integer = 12, fraction = 8)
        BigDecimal exitPrice,

        @NotNull
        @PastOrPresent
        Instant closedAt
) {
}

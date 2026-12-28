package com.danzo.backend.trade;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public record UpdateTradeRequest(
        Long setupId,

        @NotBlank
        @Size(max = 20)
        String symbol,

        @NotNull
        Direction direction,

        @NotNull
        @Positive
        @Digits(integer = 12, fraction = 8)
        BigDecimal quantity,

        @NotNull
        @Positive
        @Digits(integer = 12, fraction = 8)
        BigDecimal entryPrice,


        @Positive
        @Digits(integer = 12, fraction = 8)
        BigDecimal currentStopPrice,

        @PositiveOrZero
        Long feesCents,

        @NotNull
        @PastOrPresent
        Instant openedAt,

        Emotion emotion,
        String notes,
        Set<Mistake> mistakes
) {
}

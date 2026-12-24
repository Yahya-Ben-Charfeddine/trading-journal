package com.danzo.backend.trade;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public record TradeResponse(
        Long id,
        Long accountId,
        Long setupId,
        Long feesCents,
        Long pnlCents,
        String symbol,
        String notes,
        BigDecimal quantity,
        BigDecimal entryPrice,
        BigDecimal initialStopPrice,
        BigDecimal currentStopPrice,
        BigDecimal exitPrice,
        BigDecimal rMultiple,
        Instant openedAt,
        Instant closedAt,
        Direction direction,
        Emotion emotion,
        Set<Mistake> mistakes

) {
}

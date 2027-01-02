package com.danzo.backend.stats;

import java.math.BigDecimal;

public record BreakdownEntry(
        String group,
        int closedTrades,
        long totalPnlCents,
        BigDecimal winRatePct,
        BigDecimal expectancyR
) {
}

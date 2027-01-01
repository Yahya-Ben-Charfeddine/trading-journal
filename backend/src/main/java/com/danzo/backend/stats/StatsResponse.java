package com.danzo.backend.stats;

import java.math.BigDecimal;

public record StatsResponse(
        int closedTrades,
        int tradesWithoutStop,
        long totalPnlCents,
        BigDecimal winRatePct,
        BigDecimal expectancyR,
        BigDecimal averageWinR,
        BigDecimal averageLossR,
        BigDecimal profitFactor
) {
}

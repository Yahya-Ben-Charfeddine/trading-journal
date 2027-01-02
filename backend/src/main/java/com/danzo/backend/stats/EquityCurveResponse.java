package com.danzo.backend.stats;

import java.math.BigDecimal;
import java.util.List;

public record EquityCurveResponse(
        long startingBalanceCents, BigDecimal maxDrawdownPct, List<EquityPoint> points
) {
}

package com.danzo.backend.stats;

import java.math.BigDecimal;
import java.time.Instant;

public record EquityPoint(
        Instant closedAt,
        long balanceCents,
        BigDecimal drawdownPct
) {
}

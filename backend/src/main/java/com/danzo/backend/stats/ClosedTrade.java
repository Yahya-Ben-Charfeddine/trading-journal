package com.danzo.backend.stats;

import java.math.BigDecimal;

public record ClosedTrade(
        long pnlCents,
        BigDecimal rMultiple
) {
}

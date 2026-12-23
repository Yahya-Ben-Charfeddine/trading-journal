package com.danzo.backend.account;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String name,
        String currency,
        Long startingBalanceCents,
        BigDecimal maxRiskPct
        ) {
}

package com.danzo.backend.stats;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EquityCalculatorTests {

    @Test
    void curveAddsEachTradeToTheBalanceBefore() {
        List<Long> curve = EquityCalculator.equityCurve(1_000_000, List.of(100_000L, -220_000L, 50_000L));

        assertEquals(List.of(1_000_000L, 1_100_000L, 880_000L, 930_000L), curve);
    }

    @Test
    void accountWithoutTradesHasNoDrawdown() {
        List<Long> curve = EquityCalculator.equityCurve(1_000_000, List.of());

        assertEquals(List.of(1_000_000L), curve);
        assertEquals(new BigDecimal("0.00"), EquityCalculator.maxDrawdownPct(curve));
    }

    @Test
    void drawdownIsMeasuredFromTheHighestPoint() {
        // from 11,000 down to 8,800
        List<Long> curve = List.of(1_000_000L, 1_100_000L, 880_000L, 930_000L);

        assertEquals(new BigDecimal("20.00"), EquityCalculator.maxDrawdownPct(curve));
    }

    @Test
    void startingBalanceIsTheFirstPeak() {
        // the very first trade loses 10%
        List<Long> curve = List.of(1_000_000L, 900_000L);

        assertEquals(new BigDecimal("10.00"), EquityCalculator.maxDrawdownPct(curve));
    }

    @Test
    void losingStreakSetsANewMaxDrawdown() {
        // first drop 10%, then a new peak at 12,000 and a fall to 6,000
        List<Long> curve = List.of(1_000_000L, 900_000L, 1_200_000L, 900_000L, 600_000L);

        assertEquals(new BigDecimal("50.00"), EquityCalculator.maxDrawdownPct(curve));
    }

    @Test
    void smallerDropLaterDoesNotReplaceTheMax() {
        // 50% first, 20% later
        List<Long> curve = List.of(1_000_000L, 500_000L, 2_000_000L, 1_600_000L);

        assertEquals(new BigDecimal("50.00"), EquityCalculator.maxDrawdownPct(curve));
    }
}

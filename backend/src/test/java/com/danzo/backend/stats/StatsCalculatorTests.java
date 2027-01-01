package com.danzo.backend.stats;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StatsCalculatorTests {


    @Test
    void winRateIsRounded() {
        List<ClosedTrade> trades = List.of(trade(100, "1"), trade(-100, "-1"), trade(-100, "-1"));

        assertEquals(new BigDecimal("33.33"), StatsCalculator.winRatePct(trades));
    }

    @Test
    void breakevenTradeIsNotAWin() {
        List<ClosedTrade> trades = List.of(trade(100, "1"), trade(0, "0"));

        assertEquals(new BigDecimal("50.00"), StatsCalculator.winRatePct(trades));
    }

    @Test
    void noTradesMeansNoWinRate() {
        assertNull(StatsCalculator.winRatePct(List.of()));
    }


    @Test
    void expectancyIsPositiveWithLowWinRate() {
        List<ClosedTrade> trades = List.of(
                trade(200, "2"), trade(200, "2"),
                trade(-100, "-1"), trade(-100, "-1"), trade(-100, "-1"));

        assertEquals(new BigDecimal("0.200"), StatsCalculator.expectancy(trades));
    }

    @Test
    void expectancySkipsTradesWithoutStop() {
        List<ClosedTrade> trades = List.of(trade(200, "2"), trade(-100, "-1"), trade(500, null));

        assertEquals(new BigDecimal("0.500"), StatsCalculator.expectancy(trades));
    }

    @Test
    void noTradeWithStopMeansNoExpectancy() {
        assertNull(StatsCalculator.expectancy(List.of(trade(500, null))));
        assertNull(StatsCalculator.expectancy(List.of()));
    }

    private static ClosedTrade trade(long pnlCents, String r) {
        return new ClosedTrade(pnlCents, r == null ? null : new BigDecimal(r));
    }
}

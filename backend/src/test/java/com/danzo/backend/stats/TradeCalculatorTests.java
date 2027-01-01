package com.danzo.backend.stats;

import com.danzo.backend.trade.Direction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TradeCalculatorTests {
    @Test
    void longTradeWithProfit(){
        long pnl = TradeCalculator.pnlCents(Direction.LONG,new BigDecimal("50"),new BigDecimal("100"),new BigDecimal("104"),200);
        assertEquals(19800,pnl);
    }
    @Test
    void shortTradeWithProfit(){
        long pnl = TradeCalculator.pnlCents(Direction.SHORT,new BigDecimal("50"),new BigDecimal("100"),new BigDecimal("96"),200);
        assertEquals(19800,pnl);
    }
    @Test
    void longTradeWithLoss(){
        long pnl = TradeCalculator.pnlCents(Direction.LONG,new BigDecimal("50"),new BigDecimal("100"),new BigDecimal("98"),200);
        assertEquals(-10200,pnl);
    }
    @Test
    void halfCentsRoundToEven(){
        long pnl = TradeCalculator.pnlCents(Direction.LONG,new BigDecimal("1.5"),new BigDecimal("1.00"),new BigDecimal("1.01"),0);
        assertEquals(2,pnl);
    }

    @Test
    void riskOfLongTrade() {
        BigDecimal risk = TradeCalculator.initialRiskCents(new BigDecimal("50"), new BigDecimal("100"), new BigDecimal("98"));
        assertEquals(new BigDecimal("10000"), risk);
    }

    @Test
    void riskOfShortTrade() {
        BigDecimal risk = TradeCalculator.initialRiskCents(new BigDecimal("50"), new BigDecimal("100"), new BigDecimal("102"));
        assertEquals(new BigDecimal("10000"), risk);
    }

    @Test
    void winningTradeHasPositiveR() {
        BigDecimal r = TradeCalculator.rMultiple(19800, new BigDecimal("10000"));
        assertEquals(new BigDecimal("1.980"), r);
    }

    @Test
    void losingTradeHasNegativeR() {
        BigDecimal r = TradeCalculator.rMultiple(-10200, new BigDecimal("10000"));
        assertEquals(new BigDecimal("-1.020"), r);
    }

    @Test
    void noStopMeansNoR() {
        BigDecimal risk = TradeCalculator.initialRiskCents(new BigDecimal("50"), new BigDecimal("100"), null);
        assertNull(risk);
        assertNull(TradeCalculator.rMultiple(19800, risk));
    }

    @Test
    void riskInPercent() {
        BigDecimal risk = TradeCalculator.riskPct(new BigDecimal("10000"), 1000000);
        assertEquals(new BigDecimal("1.00"), risk);
    }

    @Test
    void noStopMeansNoRiskPct() {
        assertNull(TradeCalculator.riskPct(null, 1000000));
    }

    @Test
    void emptyAccountMeansNoRiskPct() {
        assertNull(TradeCalculator.riskPct(new BigDecimal("10000"), 0));
    }
}

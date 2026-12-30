package com.danzo.backend.stats;

import com.danzo.backend.trade.Direction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

}

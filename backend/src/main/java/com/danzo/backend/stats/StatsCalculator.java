package com.danzo.backend.stats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class StatsCalculator {
    public static BigDecimal winRatePct(List<ClosedTrade> trades) {
        if(trades.isEmpty()){
            return null;
        }
        // number of trades with a profit, times 100, divided by number of all trades (2 decimals)
        BigDecimal profitableTrades = BigDecimal.ZERO;
        for (ClosedTrade trade : trades) {
            if ((trade != null) && trade.pnlCents() > 0) {
                profitableTrades = profitableTrades.add(BigDecimal.ONE);
            }
        }
        return  profitableTrades.multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(trades.size()), 2, RoundingMode.HALF_EVEN);

    }

    public static BigDecimal expectancy(List<ClosedTrade> trades) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;

        for (ClosedTrade trade : trades) {
            if ( trade.rMultiple() != null) {
                sum = sum.add(trade.rMultiple());
                count++;
            }
        }

        if (count == 0) {
            return null;
        }
        return sum.divide(BigDecimal.valueOf(count),3,RoundingMode.HALF_EVEN);
    }
}




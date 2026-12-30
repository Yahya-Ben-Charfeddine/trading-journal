package com.danzo.backend.stats;

import com.danzo.backend.trade.Direction;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TradeCalculator {
    public static long pnlCents(Direction direction, BigDecimal quantity,
                                BigDecimal entry, BigDecimal exit, long feesCents) {
        BigDecimal differencePerShare = direction == Direction.LONG ? exit.subtract(entry) : entry.subtract(exit);
        BigDecimal pnlInCents = differencePerShare.multiply(quantity).multiply(BigDecimal.valueOf(100));
        long pnlRounded = pnlInCents.setScale(0, RoundingMode.HALF_EVEN).longValueExact();
        return pnlRounded - feesCents;
    }
}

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
    public static BigDecimal initialRiskCents(BigDecimal quantity, BigDecimal entry, BigDecimal initialStop) {
        if(!(initialStop == null)){
            return (entry.subtract(initialStop)).abs().multiply(quantity).multiply(BigDecimal.valueOf(100));
        }
        return null;

    }

    public static BigDecimal rMultiple(long pnlCents, BigDecimal initialRiskCents) {
        if (initialRiskCents==null){
            return null;
        }
        return BigDecimal.valueOf(pnlCents).divide(initialRiskCents,3,RoundingMode.HALF_EVEN);

    }
    public static BigDecimal riskPct(BigDecimal initialRiskCents, long balanceCents) {
        if(initialRiskCents == null){
            return null;
        }
        if(balanceCents <= 0){
            return null;
        }
        return initialRiskCents.multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(balanceCents),2,RoundingMode.HALF_EVEN);
    }
}

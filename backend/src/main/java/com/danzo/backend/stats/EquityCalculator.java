package com.danzo.backend.stats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EquityCalculator {
    public static List<Long> equityCurve(long startingBalanceCents, List<Long> pnlsCents){
        List<Long> curve = new ArrayList<>();
        curve.add(startingBalanceCents);
        long balance = startingBalanceCents;
        for (Long pnl : pnlsCents ){
            balance = balance + pnl;
            curve.add(balance);
        }
        return curve;
    }
    public static BigDecimal maxDrawdownPct(List<Long> curve) {
        return Collections.max(drawdownsPct(curve));

    }
    public static List<BigDecimal> drawdownsPct(List<Long> curve){
        long peak = curve.get(0);
        List<BigDecimal> drawdownsPoints = new ArrayList<>();
        for(long balance : curve){
            if(balance >= peak){
                peak = balance;
            }
            BigDecimal drop = BigDecimal.valueOf((peak-balance)*100).divide(BigDecimal.valueOf(peak),2, RoundingMode.HALF_EVEN);
            drawdownsPoints.add(drop);
        }
        return drawdownsPoints;
    }

}
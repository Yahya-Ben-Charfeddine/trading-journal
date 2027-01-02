package com.danzo.backend.stats;

import com.danzo.backend.account.TradingAccount;
import com.danzo.backend.account.TradingAccountRepo;
import com.danzo.backend.setup.Setup;
import com.danzo.backend.setup.SetupRepo;
import com.danzo.backend.shared.AccountNotFoundException;
import com.danzo.backend.shared.InvalidPeriodException;
import com.danzo.backend.shared.UserNotFoundException;
import com.danzo.backend.trade.Trade;
import com.danzo.backend.trade.TradeRepo;
import com.danzo.backend.user.User;
import com.danzo.backend.user.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class StatsService {
    private final TradeRepo tradeRepo;
    private final TradingAccountRepo tradingAccountRepo;
    private final UserRepo userRepo;
    private final SetupRepo setupRepo;

    public StatsService(TradeRepo tradeRepo, TradingAccountRepo tradingAccountRepo, UserRepo userRepo, SetupRepo setupRepo) {
        this.tradeRepo = tradeRepo;
        this.tradingAccountRepo = tradingAccountRepo;
        this.userRepo = userRepo;
        this.setupRepo = setupRepo;
    }

    public StatsResponse getStats(Long userId, Long accountId, LocalDate from , LocalDate to) {
        List<ClosedTrade> closedTrades = new ArrayList<>();
        long totalPnlCents = 0;
        int tradesWithoutStop = 0;

        for (Trade trade : closedTradesInPeriod(userId, accountId, from, to)) {
            closedTrades.add(new ClosedTrade(trade.getPnlCents(), trade.getRMultiple()));
            totalPnlCents += trade.getPnlCents();
            if (trade.getRMultiple() == null) {
                tradesWithoutStop++;
            }
        }
        return new StatsResponse(
                closedTrades.size(),
                tradesWithoutStop,
                totalPnlCents,
                StatsCalculator.winRatePct(closedTrades),
                StatsCalculator.expectancy(closedTrades),
                StatsCalculator.averageWinR(closedTrades),
                StatsCalculator.averageLossR(closedTrades),
                StatsCalculator.profitFactor(closedTrades)
        );
    }
    public EquityCurveResponse getEquityCurve(Long userId, Long accountId){
        TradingAccount account = tradingAccountRepo.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new AccountNotFoundException());
        List<Trade> trades = tradeRepo.findAllByAccountIdAndClosedAtIsNotNullOrderByClosedAtAsc(accountId);
        List<Long> pnls = new ArrayList<>();
        for (Trade trade : trades) {
            pnls.add(trade.getPnlCents());
        }
        List<Long> curve = EquityCalculator.equityCurve(account.getStartingBalanceCents(), pnls);
        List<BigDecimal> drawdowns = EquityCalculator.drawdownsPct(curve);

        List<EquityPoint> points = new ArrayList<>();
        for (int i = 0; i < trades.size(); i++) {
            points.add(new EquityPoint(
                    trades.get(i).getClosedAt(),
                    curve.get(i + 1),
                    drawdowns.get(i + 1)
            ));
        }

        return new EquityCurveResponse(
                account.getStartingBalanceCents(),
                EquityCalculator.maxDrawdownPct(curve),
                points
        );    }

    private ZoneId zoneOf(Long userId) {
        User user = userRepo.findById(userId).orElseThrow(()->new UserNotFoundException());
        return ZoneId.of(user.getTimezone());
    }

    private List<Trade> closedTradesInPeriod(Long userId, Long accountId, LocalDate from, LocalDate to) {
        if(from!=null && to!=null && from.isAfter(to)){
            throw new InvalidPeriodException();
        }
        if(tradingAccountRepo.findByIdAndUserId(accountId,userId).isEmpty()){
            throw new AccountNotFoundException();
        }
        Period period=Period.of(from,to,zoneOf(userId));
        List<Trade> trades = new ArrayList<>();
        for(Trade trade : tradeRepo.findAllByAccountIdAndClosedAtIsNotNullOrderByClosedAtAsc(accountId)){
            if(period.contains(trade.getClosedAt())){
                trades.add(trade);
            }
        }
        return trades;

    }
    private String groupOf(Trade trade, BreakdownBy by, ZoneId zone, Map<Long, String> setupNames) {
        return switch (by) {
            case SETUP -> setupNames.get(trade.getSetupId());
            case EMOTION -> trade.getEmotion() == null ? null : trade.getEmotion().name();
            case WEEKDAY -> trade.getClosedAt().atZone(zone).getDayOfWeek().name();
        };
    }
    public List<BreakdownEntry> getBreakdown(Long userId, Long accountId, BreakdownBy by, LocalDate from, LocalDate to) {
        ZoneId zone = zoneOf(userId);

        Map<Long, String> setupNames = new HashMap<>();
        for (Setup setup : setupRepo.findAllByUserId(userId)) {
            setupNames.put(setup.getId(), setup.getName());
        }

        Map<String, List<ClosedTrade>> groups = new LinkedHashMap<>();
        for (Trade trade : closedTradesInPeriod(userId, accountId, from, to)) {
            String group = groupOf(trade, by, zone, setupNames);
            groups.computeIfAbsent(group, key -> new ArrayList<>())
                    .add(new ClosedTrade(trade.getPnlCents(), trade.getRMultiple()));
        }
        List<BreakdownEntry> entries = new ArrayList<>();
        for (Map.Entry<String, List<ClosedTrade>> group : groups.entrySet()) {
            List<ClosedTrade> trades = group.getValue();
            long totalPnlCents = 0;
            for (ClosedTrade trade : trades) {
                totalPnlCents += trade.pnlCents();
            }
            entries.add(new BreakdownEntry(
                    group.getKey(),
                    trades.size(),
                    totalPnlCents,
                    StatsCalculator.winRatePct(trades),
                    StatsCalculator.expectancy(trades)
            ));
        }
        return entries;
    }
}

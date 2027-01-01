package com.danzo.backend.stats;

import com.danzo.backend.account.TradingAccountRepo;
import com.danzo.backend.shared.AccountNotFoundException;
import com.danzo.backend.trade.Trade;
import com.danzo.backend.trade.TradeRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatsService {
    private final TradeRepo tradeRepo;
    private final TradingAccountRepo tradingAccountRepo;

    public StatsService(TradeRepo tradeRepo, TradingAccountRepo tradingAccountRepo) {
        this.tradeRepo = tradeRepo;
        this.tradingAccountRepo = tradingAccountRepo;
    }

    public StatsResponse getStats(Long userId, Long accountId) {
        if (tradingAccountRepo.findByIdAndUserId(accountId, userId).isEmpty()) {
            throw new AccountNotFoundException();
        }

        List<ClosedTrade> closedTrades = new ArrayList<>();
        long totalPnlCents = 0;
        int tradesWithoutStop = 0;

        for (Trade trade : tradeRepo.findAllByAccountIdAndClosedAtIsNotNullOrderByClosedAtAsc(accountId)) {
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
}

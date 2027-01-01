package com.danzo.backend.trade;

import com.danzo.backend.account.TradingAccountRepo;
import com.danzo.backend.setup.SetupRepo;
import com.danzo.backend.shared.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class TradeService {
    private final TradeRepo tradeRepo;
    private final TradingAccountRepo tradingAccountRepo;
    private final SetupRepo setupRepo;

    public TradeService(TradeRepo tradeRepo, TradingAccountRepo tradingAccountRepo, SetupRepo setupRepo) {
        this.tradeRepo = tradeRepo;
        this.tradingAccountRepo = tradingAccountRepo;
        this.setupRepo = setupRepo;
    }

    public TradeResponse create(Long userId, Long accountId, CreateTradeRequest request) {
        checkAccountBelongsToUser(accountId, userId);
        checkSetupBelongsToUser(request.setupId(), userId);
        checkStop(request.direction(), request.entryPrice(), request.initialStopPrice());

        Trade trade = Trade.builder()
                .accountId(accountId)
                .setupId(request.setupId())
                .symbol(request.symbol().trim().toUpperCase(Locale.ROOT))
                .direction(request.direction())
                .quantity(request.quantity())
                .entryPrice(request.entryPrice())
                .initialStopPrice(request.initialStopPrice())
                .feesCents(request.feesCents())
                .openedAt(request.openedAt())
                .emotion(request.emotion())
                .notes(request.notes())
                .mistakes(request.mistakes())
                .build();

        return toResponse(tradeRepo.save(trade));
    }

    public List<TradeResponse> list(Long userId, Long accountId) {
        checkAccountBelongsToUser(accountId, userId);

        List<TradeResponse> responses = new ArrayList<>();
        for (Trade trade : tradeRepo.findAllByAccountIdOrderByOpenedAtDesc(accountId)) {
            responses.add(toResponse(trade));
        }
        return responses;
    }

    private void checkAccountBelongsToUser(Long accountId, Long userId) {
        if (tradingAccountRepo.findByIdAndUserId(accountId, userId).isEmpty()) {
            throw new AccountNotFoundException();
        }
    }

    private void checkSetupBelongsToUser(Long setupId, Long userId) {
        if (setupId == null) {
            return;
        }
        if (setupRepo.findByIdAndUserId(setupId, userId).isEmpty()) {
            throw new SetupNotFoundException();
        }
    }

    private void checkStop(Direction direction, BigDecimal entry, BigDecimal stop) {
        if (stop == null) {
            return;
        }
        int comparison = stop.compareTo(entry);
        boolean valid = direction == Direction.LONG ? comparison < 0 : comparison > 0;
        if (!valid) {
            throw new InvalidStopException();
        }
    }

    private TradeResponse toResponse(Trade trade) {
        return new TradeResponse(
                trade.getId(),
                trade.getAccountId(),
                trade.getSetupId(),
                trade.getFeesCents(),
                trade.getPnlCents(),
                trade.getSymbol(),
                trade.getNotes(),
                trade.getQuantity(),
                trade.getEntryPrice(),
                trade.getInitialStopPrice(),
                trade.getCurrentStopPrice(),
                trade.getExitPrice(),
                trade.getRMultiple(),
                trade.getOpenedAt(),
                trade.getClosedAt(),
                trade.getDirection(),
                trade.getEmotion(),
                Set.copyOf(trade.getMistakes()) 
        );
    }
    private Trade findOwnTrade(Long userId, Long tradeId) {

        Trade trade = tradeRepo.findById(tradeId).orElseThrow(()-> new TradeNotFoundException());
        if(tradingAccountRepo.findByIdAndUserId(trade.getAccountId(),userId).isEmpty()){
            throw new TradeNotFoundException();
        }
        return trade;
    }
    public void delete(Long userId, Long tradeId){
        Trade trade = findOwnTrade(userId,tradeId);
        tradeRepo.delete(trade);
    }
    public TradeResponse update(Long userId, Long tradeId, UpdateTradeRequest request){
        Trade trade = findOwnTrade(userId,tradeId);
        checkSetupBelongsToUser(request.setupId(),userId);
        checkStop(request.direction(),request.entryPrice(),trade.getInitialStopPrice());
        if (trade.getClosedAt() != null && request.openedAt().isAfter(trade.getClosedAt())) {
            throw new InvalidCloseDateException();
        }
        trade.update(request.setupId(), request.symbol().trim().toUpperCase(Locale.ROOT), request.direction(),request.quantity(),request.entryPrice(),request.currentStopPrice(),
                request.feesCents(), request.openedAt(),request.emotion(), request.notes(), request.mistakes());
        return toResponse(trade);
    }
    public TradeResponse close(Long userId, Long tradeId, CloseTradeRequest request){
        Trade trade = findOwnTrade(userId,tradeId);
        if(trade.getClosedAt()!=null){
            throw new TradeAlreadyClosedException();
        }
        if(request.closedAt().isBefore(trade.getOpenedAt())){
            throw new InvalidCloseDateException();
        }
        trade.close(request.exitPrice(),request.closedAt());
        return toResponse(trade);
    }
}

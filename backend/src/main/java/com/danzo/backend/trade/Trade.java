package com.danzo.backend.trade;

import com.danzo.backend.stats.TradeCalculator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "trades")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Trade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false, updatable = false)
    private Long accountId;

    @Column(name = "setup_id")
    private Long setupId;

    @Column(name = "fees_cents", nullable = false )
    private Long feesCents;

    @Column(name = "pnl_cents")
    private Long pnlCents;

    @Column(name = "symbol", nullable = false)
    private String symbol;

    @Column(name = "notes")
    private String notes;

    @Column(name = "quantity", nullable = false)
    private BigDecimal quantity;

    @Column(name = "entry_price", nullable = false)
    private BigDecimal entryPrice;

    @Column(name = "initial_stop_price", updatable = false)
    private BigDecimal initialStopPrice;

    @Column(name = "current_stop_price")
    private BigDecimal currentStopPrice;

    @Column(name = "exit_price")
    private BigDecimal exitPrice;

    @Column(name = "r_multiple")
    private BigDecimal rMultiple;

    @Column(name = "opened_at", nullable = false)
    private Instant openedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction", nullable = false)
    private Direction direction;


    @Enumerated(EnumType.STRING)
    @Column(name = "emotion")
    private Emotion emotion;

    @ElementCollection
    @CollectionTable(name = "trade_mistakes", joinColumns = @JoinColumn(name = "trade_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "mistake", nullable = false)
    private Set<Mistake> mistakes = new HashSet<>();

    @Builder
    public Trade(Long accountId, Long setupId, String symbol, Direction direction, BigDecimal quantity, BigDecimal entryPrice, BigDecimal initialStopPrice, Long feesCents, Instant openedAt, Emotion emotion, String notes, Set<Mistake> mistakes) {
        this.accountId = accountId;
        this.setupId = setupId;
        this.symbol = symbol;
        this.direction = direction;
        this.quantity = quantity;
        this.entryPrice = entryPrice;
        this.initialStopPrice = initialStopPrice;
        this.feesCents = feesCents == null ? 0L : feesCents;
        this.openedAt = openedAt;
        this.emotion = emotion;
        this.notes = notes;
        this.mistakes = mistakes == null ? new HashSet<>() : new HashSet<>(mistakes);
        this.currentStopPrice = initialStopPrice;
    }
    public void update(Long setupId, String symbol, Direction direction, BigDecimal quantity,
                       BigDecimal entryPrice, BigDecimal currentStopPrice, Long feesCents,
                       Instant openedAt, Emotion emotion, String notes, Set<Mistake> mistakes){
        this.setupId = setupId;
        this.symbol = symbol;
        this.direction = direction;
        this.quantity = quantity;
        this.entryPrice = entryPrice;
        this.currentStopPrice = currentStopPrice;
        this.feesCents = feesCents == null ? 0L : feesCents;
        this.openedAt = openedAt;
        this.emotion = emotion;
        this.notes = notes;
        this.mistakes.clear();
        if (mistakes != null) {
            this.mistakes.addAll(mistakes);
        }
        if (closedAt != null) {
            calculateResult();
        }
    }
    public void close(BigDecimal exitPrice, Instant closedAt) {
        this.exitPrice = exitPrice;
        this.closedAt = closedAt;
        calculateResult();
    }

    private void calculateResult() {
        this.pnlCents = TradeCalculator.pnlCents(getDirection(),getQuantity(),getEntryPrice(),getExitPrice(),getFeesCents());
        BigDecimal risk = TradeCalculator.initialRiskCents(getQuantity(),getEntryPrice(),getInitialStopPrice());
        this.rMultiple = TradeCalculator.rMultiple(getPnlCents(),risk);
    }
}


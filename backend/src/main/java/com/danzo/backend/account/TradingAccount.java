package com.danzo.backend.account;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "trading_accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TradingAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "name",nullable = false)
    private String name;

    @Column(name = "currency",nullable = false)
    private String currency;


    @Column(name = "starting_balance_cents",nullable = false)
    private Long startingBalanceCents;

    @Column(name = "max_risk_pct",nullable = false)
    private BigDecimal maxRiskPct;

    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;


    public TradingAccount(Long userId, String name, String currency, Long startingBalanceCents, BigDecimal maxRiskPct) {
        this.userId = userId;
        this.name = name;
        this.currency = currency;
        this.startingBalanceCents = startingBalanceCents;
        this.maxRiskPct = maxRiskPct;
    }


}

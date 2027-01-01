package com.danzo.backend.trade;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeRepo extends JpaRepository<Trade,Long> {
    List<Trade> findAllByAccountIdOrderByOpenedAtDesc(Long accountId);
    List<Trade> findAllByAccountIdAndClosedAtIsNotNullOrderByClosedAtAsc(Long accountId);
}

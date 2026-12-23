package com.danzo.backend.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TradingAccountRepo extends JpaRepository<TradingAccount,Long> {
    List<TradingAccount> findAllByUserId(Long userId);
    Optional<TradingAccount> findByIdAndUserId(Long id, Long userId);

}

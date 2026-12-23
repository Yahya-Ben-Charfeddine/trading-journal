package com.danzo.backend.account;

import com.danzo.backend.shared.UserNotFoundException;
import com.danzo.backend.user.UserRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {
    private final TradingAccountRepo tradingAccountRepo;
    private final UserRepo userRepo;

    public AccountService(TradingAccountRepo tradingAccountRepo, UserRepo userRepo) {
        this.tradingAccountRepo = tradingAccountRepo;
        this.userRepo = userRepo;
    }

    public AccountResponse create(Long userId, CreateAccountRequest request){
        if(!userRepo.existsById(userId)){
            throw new UserNotFoundException();
        }
        TradingAccount saved = new TradingAccount(
                userId,
                request.name(),
                request.currency(),
                request.startingBalanceCents(),
                request.maxRiskPct()
        );
        tradingAccountRepo.save(saved);
        return toResponse(saved);

    }
    public List<AccountResponse> list(Long userId){
        if(!userRepo.existsById(userId)){
            throw new UserNotFoundException();
        }
        List<AccountResponse> responses = new ArrayList<>();
        for(TradingAccount tradingAccount : tradingAccountRepo.findAllByUserId(userId)){
            AccountResponse accountResponse = toResponse(tradingAccount);
            responses.add(accountResponse);
        }
        return responses;
    }
    private AccountResponse toResponse(TradingAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getCurrency(),
                account.getStartingBalanceCents(),
                account.getMaxRiskPct()
        );
    }
}

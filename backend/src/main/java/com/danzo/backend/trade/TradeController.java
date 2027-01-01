package com.danzo.backend.trade;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TradeController {
    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping("/accounts/{accountId}/trades")
    public ResponseEntity<TradeResponse> createTrade(
            @PathVariable Long accountId,
            @RequestBody @Valid CreateTradeRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        TradeResponse response = tradeService.create(userId, accountId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/accounts/{accountId}/trades")
    public ResponseEntity<List<TradeResponse>> listTrades(
            @PathVariable Long accountId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(tradeService.list(userId, accountId));
    }
    @DeleteMapping("/trades/{tradeId}")
    public ResponseEntity<Void> deleteTrade(@PathVariable Long tradeId, @AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        tradeService.delete(userId, tradeId);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/trades/{tradeId}")
    public ResponseEntity<TradeResponse> updateTrade(@Valid @RequestBody UpdateTradeRequest request,
                                                     @PathVariable Long tradeId,
                                                     @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());
        TradeResponse response = tradeService.update(userId,tradeId,request);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
    @PostMapping("/trades/{tradeId}/close")
    public ResponseEntity<TradeResponse> closeTrade(@Valid @RequestBody CloseTradeRequest request,
                                           @PathVariable Long tradeId,
                                           @AuthenticationPrincipal Jwt jwt){
        Long userId = Long.valueOf(jwt.getSubject());
        TradeResponse response = tradeService.close(userId, tradeId, request);
        return ResponseEntity.ok(response);


    }
}

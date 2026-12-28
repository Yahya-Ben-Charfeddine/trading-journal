package com.danzo.backend.shared;

public class TradeNotFoundException extends RuntimeException {
    public TradeNotFoundException() {
        super("Trade not found");
    }
}

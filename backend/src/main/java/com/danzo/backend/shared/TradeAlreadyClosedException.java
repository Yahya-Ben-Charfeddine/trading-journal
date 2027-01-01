package com.danzo.backend.shared;

public class TradeAlreadyClosedException extends RuntimeException {
    public TradeAlreadyClosedException() {
        super("Trade is already closed");
    }
}

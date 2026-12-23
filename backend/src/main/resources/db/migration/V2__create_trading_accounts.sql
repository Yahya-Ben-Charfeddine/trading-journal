CREATE TABLE trading_accounts(
    id                                  BIGSERIAL PRIMARY KEY,
    user_id                             BIGINT NOT NULL REFERENCES users(id),
    name                                VARCHAR(100) NOT NULL,
    currency                            VARCHAR(3) NOT NULL,
    starting_balance_cents              BIGINT NOT NULL,
    max_risk_pct                        NUMERIC(5,2) NOT NULL DEFAULT 1.00,
    created_at                          TIMESTAMPTZ NOT NULL DEFAULT now()

);
CREATE INDEX idx_trading_accounts_user_id ON trading_accounts(user_id);
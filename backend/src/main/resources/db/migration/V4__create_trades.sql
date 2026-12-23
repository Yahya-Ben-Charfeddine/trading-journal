CREATE TABLE trades (
    id                  BIGSERIAL PRIMARY KEY,
    account_id          BIGINT         NOT NULL REFERENCES trading_accounts(id),
    setup_id            BIGINT         REFERENCES setups(id),
    symbol              VARCHAR(20)    NOT NULL,
    direction           VARCHAR(5)     NOT NULL,
    quantity            NUMERIC(20,8)  NOT NULL,
    entry_price         NUMERIC(20,8)  NOT NULL,
    initial_stop_price  NUMERIC(20,8),
    current_stop_price  NUMERIC(20,8),
    exit_price          NUMERIC(20,8),
    fees_cents          BIGINT         NOT NULL DEFAULT 0,
    opened_at           TIMESTAMPTZ    NOT NULL,
    closed_at           TIMESTAMPTZ,
    emotion             VARCHAR(20),
    notes               TEXT,
    pnl_cents           BIGINT,
    r_multiple          NUMERIC(8,3)
);

CREATE INDEX idx_trades_account_id ON trades(account_id);

CREATE TABLE trade_mistakes (
    trade_id    BIGINT       NOT NULL REFERENCES trades(id) ON DELETE CASCADE,
    mistake     VARCHAR(20)  NOT NULL,
    PRIMARY KEY (trade_id, mistake)
);

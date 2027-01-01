CREATE TABLE trades
(
    id            BIGSERIAL PRIMARY KEY,
    buy_order_id  BIGINT NOT NULL REFERENCES orders(id),
    sell_order_id BIGINT NOT NULL REFERENCES orders(id),
    symbol        VARCHAR(20)    NOT NULL,
    price         NUMERIC(12, 2) NOT NULL,
    quantity      INTEGER        NOT NULL,
    executed_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);
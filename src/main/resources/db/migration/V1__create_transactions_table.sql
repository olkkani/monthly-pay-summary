CREATE TABLE transactions
(
    id               BIGINT PRIMARY KEY,
    created_at       TIMESTAMP    NOT NULL,
    name             VARCHAR(255) NOT NULL,
    price            BIGINT       NOT NULL,
    transaction_type INT          NOT NULL,
    CONSTRAINT uk_created_at_name_price
        UNIQUE (created_at, name, price)

);

CREATE INDEX idx_transactions_created_at ON transactions (created_at);
CREATE INDEX idx_transactions_transaction_type ON transactions (transaction_type);

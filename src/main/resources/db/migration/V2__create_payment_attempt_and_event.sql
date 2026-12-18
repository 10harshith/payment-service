CREATE TABLE payment_attempt (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    public_id         CHAR(36)      NOT NULL,
    order_id          BIGINT        NOT NULL,
    gateway           VARCHAR(20)   NOT NULL,
    gateway_order_id  VARCHAR(100)  NULL,
    amount_minor      BIGINT        NOT NULL,
    status            VARCHAR(20)   NOT NULL DEFAULT 'INITIATED',
    failure_reason    VARCHAR(500)  NULL,
    created_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_payment_attempt              PRIMARY KEY (id),
    CONSTRAINT uk_payment_attempt_public_id    UNIQUE (public_id),
    CONSTRAINT uk_payment_attempt_gateway_ref  UNIQUE (gateway, gateway_order_id),
    CONSTRAINT fk_payment_attempt_order        FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT chk_payment_attempt_amount      CHECK (amount_minor > 0)
);

CREATE INDEX idx_payment_attempt_order ON payment_attempt (order_id);

CREATE TABLE payment_event (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    payment_attempt_id  BIGINT       NOT NULL,
    event_type          VARCHAR(64)  NOT NULL,
    raw_payload         JSON         NULL,
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_payment_event          PRIMARY KEY (id),
    CONSTRAINT fk_payment_event_attempt  FOREIGN KEY (payment_attempt_id) REFERENCES payment_attempt (id)
);

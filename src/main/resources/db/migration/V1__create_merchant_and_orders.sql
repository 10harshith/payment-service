CREATE TABLE merchant (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    name             VARCHAR(100)  NOT NULL,
    api_key          VARCHAR(64)   NOT NULL,
    callback_url     VARCHAR(500)  NOT NULL,
    default_gateway  VARCHAR(20)   NOT NULL,
    active           BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
                                   ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_merchant PRIMARY KEY (id),
    CONSTRAINT uk_merchant_api_key UNIQUE (api_key)
);

CREATE TABLE orders (
    id                  BIGINT        NOT NULL AUTO_INCREMENT,
    public_id           CHAR(36)      NOT NULL,
    merchant_id         BIGINT        NOT NULL,
    merchant_order_ref  VARCHAR(100)  NOT NULL,
    amount_minor        BIGINT        NOT NULL,
    currency            CHAR(3)       NOT NULL,
    status              VARCHAR(20)   NOT NULL DEFAULT 'CREATED',
    expires_at          DATETIME      NOT NULL,
    created_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
                                      ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_orders                  PRIMARY KEY (id),
    CONSTRAINT uk_orders_public_id        UNIQUE (public_id),
    CONSTRAINT uk_orders_merchant_ref     UNIQUE (merchant_id, merchant_order_ref),
    CONSTRAINT fk_orders_merchant         FOREIGN KEY (merchant_id) REFERENCES merchant (id),
    CONSTRAINT chk_orders_amount_positive CHECK (amount_minor > 0)
);
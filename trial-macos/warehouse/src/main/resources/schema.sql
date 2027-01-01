-- Runs at every start (Oracle 23ai).

CREATE TABLE IF NOT EXISTS stock_balance (
    sku            VARCHAR2(40)  NOT NULL,
    quantity       NUMBER(12)    NOT NULL,
    reorder_level  NUMBER(12)    NOT NULL,
    updated_at     TIMESTAMP     NOT NULL,
    CONSTRAINT pk_stock_balance PRIMARY KEY (sku)
);

-- One row per movement that has been applied to a balance.
CREATE TABLE IF NOT EXISTS processed_movement (
    movement_id    VARCHAR2(64)  NOT NULL,
    sku            VARCHAR2(40)  NOT NULL,
    quantity       NUMBER(12)    NOT NULL,
    device_id      VARCHAR2(40),
    processed_at   TIMESTAMP     NOT NULL,
    CONSTRAINT pk_processed_movement PRIMARY KEY (movement_id)
);

CREATE TABLE IF NOT EXISTS stock_count (
    count_id           VARCHAR2(64)  NOT NULL,
    sku                VARCHAR2(40)  NOT NULL,
    previous_quantity  NUMBER(12)    NOT NULL,
    counted_quantity   NUMBER(12)    NOT NULL,
    counted_at         TIMESTAMP     NOT NULL,
    counted_by         VARCHAR2(40),
    note               VARCHAR2(200),
    CONSTRAINT pk_stock_count PRIMARY KEY (count_id)
);

CREATE TABLE IF NOT EXISTS write_off (
    write_off_id   VARCHAR2(64)  NOT NULL,
    sku            VARCHAR2(40)  NOT NULL,
    quantity       NUMBER(12)    NOT NULL,
    quantity_left  NUMBER(12)    NOT NULL,
    reason         VARCHAR2(200),
    CONSTRAINT pk_write_off PRIMARY KEY (write_off_id)
);

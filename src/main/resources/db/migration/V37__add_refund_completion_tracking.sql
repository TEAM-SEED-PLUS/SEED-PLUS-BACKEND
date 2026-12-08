ALTER TABLE payments
    ADD COLUMN refunded_amount BIGINT,
    ADD COLUMN refunded_at TIMESTAMPTZ;

ALTER TABLE payments
    DROP CONSTRAINT chk_payments_status,
    ADD CONSTRAINT chk_payments_status CHECK (status IN ('READY', 'COMPLETED', 'CANCELED', 'REFUNDED', 'FAILED'));

ALTER TABLE subscriptions
    ADD COLUMN last_payment_id BIGINT REFERENCES payments (payment_id),
    ADD COLUMN refunded_at TIMESTAMPTZ;

ALTER TABLE subscriptions
    DROP CONSTRAINT chk_subscriptions_status,
    ADD CONSTRAINT chk_subscriptions_status CHECK (status IN ('PENDING', 'ACTIVE', 'PAYMENT_FAILED', 'CANCELED', 'REFUNDED', 'EXPIRED'));

ALTER TABLE report_purchase_entitlements
    ADD COLUMN revoked_at TIMESTAMPTZ;

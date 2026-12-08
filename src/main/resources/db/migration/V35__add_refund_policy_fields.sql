ALTER TABLE refund_requests
    ADD COLUMN expected_refund_amount BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN used_days INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN calculated_at TIMESTAMPTZ NOT NULL DEFAULT now();

ALTER TABLE report_purchase_entitlements
    ADD COLUMN report_generated_at TIMESTAMPTZ;

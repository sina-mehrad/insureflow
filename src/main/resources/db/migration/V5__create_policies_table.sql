ALTER TABLE insurance_offers
    ADD CONSTRAINT uk_insurance_offers_id_quotation
        UNIQUE (id, quotation_id);

CREATE TABLE policies
(
    id             UUID           NOT NULL,
    policy_number  VARCHAR(50)    NOT NULL,
    customer_id    UUID           NOT NULL,
    quotation_id   UUID           NOT NULL,
    offer_id       UUID           NOT NULL,
    premium        NUMERIC(19, 0) NOT NULL,
    status         VARCHAR(20)    NOT NULL,
    issued_at      TIMESTAMPTZ    NOT NULL,
    coverage_start DATE           NOT NULL,
    coverage_end   DATE           NOT NULL,

    CONSTRAINT pk_policies PRIMARY KEY (id),

    CONSTRAINT uk_policies_policy_number UNIQUE (policy_number),

    CONSTRAINT uk_policies_quotation UNIQUE (quotation_id),

    CONSTRAINT fk_policies_customer
        FOREIGN KEY (customer_id)
            REFERENCES users (id)
            ON DELETE RESTRICT,

    CONSTRAINT fk_policies_quotation_offer
        FOREIGN KEY (offer_id, quotation_id)
            REFERENCES insurance_offers (id, quotation_id)
            ON DELETE RESTRICT,

    CONSTRAINT ck_policies_premium CHECK (premium > 0),

    CONSTRAINT ck_policies_status CHECK (status IN ('ISSUED')),

    CONSTRAINT ck_policies_coverage_period CHECK (coverage_end > coverage_start)
);

CREATE INDEX idx_policies_customer_issued_at ON policies (customer_id, issued_at DESC);

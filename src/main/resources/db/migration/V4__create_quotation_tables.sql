CREATE TABLE quotations
(
    id                           UUID        NOT NULL,
    customer_id                  UUID        NOT NULL,
    vehicle_type                 VARCHAR(30) NOT NULL,
    manufacturing_year           INTEGER     NOT NULL,
    no_claim_discount_percentage INTEGER     NOT NULL,
    previous_claims_count        INTEGER     NOT NULL,
    created_at                   TIMESTAMPTZ NOT NULL,
    expires_at                   TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_quotations PRIMARY KEY (id),

    CONSTRAINT fk_quotations_customer
        FOREIGN KEY (customer_id)
            REFERENCES users (id)
            ON DELETE RESTRICT,

    CONSTRAINT ck_quotations_vehicle_type
        CHECK (vehicle_type IN (
                                'PASSENGER_CAR',
                                'MOTORCYCLE',
                                'TRUCK')),

    CONSTRAINT ck_quotations_manufacturing_year CHECK (manufacturing_year >= 1900),

    CONSTRAINT ck_quotations_no_claim_discount CHECK (no_claim_discount_percentage BETWEEN 0 AND 70),

    CONSTRAINT ck_quotations_previous_claims CHECK (previous_claims_count >= 0),

    CONSTRAINT ck_quotations_expiration CHECK (expires_at > created_at)
);

CREATE TABLE insurance_offers
(
    id             UUID           NOT NULL,
    quotation_id   UUID           NOT NULL,
    product_id     UUID           NOT NULL,
    company_id     UUID           NOT NULL,
    base_premium   NUMERIC(19, 0) NOT NULL,
    final_premium  NUMERIC(19, 0) NOT NULL,
    coverage_limit NUMERIC(19, 0) NOT NULL,

    CONSTRAINT pk_insurance_offers PRIMARY KEY (id),

    CONSTRAINT fk_insurance_offers_quotation
        FOREIGN KEY (quotation_id)
            REFERENCES quotations (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_insurance_offers_product
        FOREIGN KEY (product_id)
            REFERENCES insurance_products (id)
            ON DELETE RESTRICT,

    CONSTRAINT fk_insurance_offers_company
        FOREIGN KEY (company_id)
            REFERENCES insurance_companies (id)
            ON DELETE RESTRICT,

    CONSTRAINT uk_insurance_offers_quotation_product UNIQUE (quotation_id, product_id),

    CONSTRAINT ck_insurance_offers_base_premium CHECK (base_premium > 0),

    CONSTRAINT ck_insurance_offers_final_premium CHECK (final_premium > 0),

    CONSTRAINT ck_insurance_offers_coverage_limit CHECK (coverage_limit > 0)
);

CREATE INDEX idx_quotations_customer_created_at ON quotations (customer_id, created_at DESC);

CREATE INDEX idx_insurance_offers_quotation_premium ON insurance_offers (quotation_id, final_premium);

CREATE INDEX idx_insurance_offers_product ON insurance_offers (product_id);

CREATE INDEX idx_insurance_offers_company ON insurance_offers (company_id);

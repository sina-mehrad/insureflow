CREATE TABLE insurance_companies
(
    id     UUID         NOT NULL,
    code   VARCHAR(50)  NOT NULL,
    name   VARCHAR(150) NOT NULL,
    active BOOLEAN      NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_insurance_companies PRIMARY KEY (id),

    CONSTRAINT uk_insurance_companies_code UNIQUE (code),

    CONSTRAINT ck_insurance_companies_code_not_blank CHECK (length(trim(code)) > 0),

    CONSTRAINT ck_insurance_companies_name_not_blank CHECK (length(trim(name)) > 0)
);

CREATE TABLE insurance_products
(
    id             UUID           NOT NULL,
    company_id     UUID           NOT NULL,
    code           VARCHAR(50)    NOT NULL,
    name           VARCHAR(150)   NOT NULL,
    base_premium   NUMERIC(19, 0) NOT NULL,
    coverage_limit NUMERIC(19, 0) NOT NULL,
    active         BOOLEAN        NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_insurance_products PRIMARY KEY (id),

    CONSTRAINT fk_insurance_products_company
        FOREIGN KEY (company_id)
            REFERENCES insurance_companies (id)
            ON DELETE RESTRICT,

    CONSTRAINT uk_insurance_products_company_code UNIQUE (company_id, code),

    CONSTRAINT ck_insurance_products_code_not_blank CHECK (length(trim(code)) > 0),

    CONSTRAINT ck_insurance_products_name_not_blank CHECK (length(trim(name)) > 0),

    CONSTRAINT ck_insurance_products_base_premium_positive CHECK (base_premium > 0),

    CONSTRAINT ck_insurance_products_coverage_limit_positive CHECK (coverage_limit > 0)
);

CREATE INDEX idx_insurance_companies_active_name
    ON insurance_companies (active, name);

CREATE INDEX idx_insurance_products_company_active_name
    ON insurance_products (company_id, active, name);

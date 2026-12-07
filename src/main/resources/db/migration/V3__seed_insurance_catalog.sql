INSERT INTO insurance_companies (id, code, name, active)
VALUES ('10000000-0000-0000-0000-000000000001',
        'ATLAS', 'Atlas Insurance', TRUE),

       ('10000000-0000-0000-0000-000000000002',
        'NOVA', 'Nova Insurance', TRUE),

       ('10000000-0000-0000-0000-000000000003',
        'PARS', 'Pars Insurance', TRUE);

INSERT INTO insurance_products
    (id, company_id, code, name, base_premium, coverage_limit, active)
VALUES ('20000000-0000-0000-0000-000000000001',
        '10000000-0000-0000-0000-000000000001',
        'STANDARD', 'Third-Party Standard',
        65000000, 500000000, TRUE),

       ('20000000-0000-0000-0000-000000000002',
        '10000000-0000-0000-0000-000000000001',
        'PREMIUM', 'Third-Party Premium',
        85000000, 1000000000, TRUE),

       ('20000000-0000-0000-0000-000000000003',
        '10000000-0000-0000-0000-000000000002',
        'STANDARD', 'Third-Party Standard',
        62000000, 500000000, TRUE),

       ('20000000-0000-0000-0000-000000000004',
        '10000000-0000-0000-0000-000000000002',
        'PREMIUM', 'Third-Party Premium',
        80000000, 1000000000, TRUE),

       ('20000000-0000-0000-0000-000000000005',
        '10000000-0000-0000-0000-000000000003',
        'STANDARD', 'Third-Party Standard',
        67000000, 500000000, TRUE);

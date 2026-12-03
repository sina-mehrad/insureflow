CREATE TABLE users
(
    id            UUID                     NOT NULL,
    email         VARCHAR(254)             NOT NULL,
    password_hash VARCHAR(255)             NOT NULL,
    role          VARCHAR(20)              NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (id),

    CONSTRAINT uk_users_email UNIQUE (email),

    CONSTRAINT ck_users_role CHECK (role IN ('CUSTOMER', 'ADMIN'))
);
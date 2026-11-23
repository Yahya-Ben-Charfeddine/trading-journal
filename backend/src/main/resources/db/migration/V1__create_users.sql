CREATE TABLE users (
                       id              BIGSERIAL PRIMARY KEY,
                       email           VARCHAR(255) NOT NULL UNIQUE,
                       password_hash   VARCHAR(255) NOT NULL,
                       email_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
                       timezone        VARCHAR(50)  NOT NULL DEFAULT 'Europe/Berlin',
                       created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
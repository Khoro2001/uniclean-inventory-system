-- UniClean schema. Safe to run more than once.

CREATE TABLE IF NOT EXISTS users (
    id            SERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('STOREKEEPER', 'SUPERVISOR')),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS suppliers (
    id             SERIAL PRIMARY KEY,
    name           VARCHAR(120) NOT NULL UNIQUE,
    contact_person VARCHAR(100) NOT NULL,
    phone          VARCHAR(20),
    email          VARCHAR(120),
    address        TEXT,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS materials (
    id                 SERIAL PRIMARY KEY,
    name               VARCHAR(120) NOT NULL UNIQUE,
    description        VARCHAR(255),
    unit               VARCHAR(30)  NOT NULL,
    quantity_available INTEGER      NOT NULL DEFAULT 0 CHECK (quantity_available >= 0),
    reorder_level      INTEGER      NOT NULL DEFAULT 0 CHECK (reorder_level >= 0),
    supplier_id        INTEGER REFERENCES suppliers (id) ON DELETE SET NULL,
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS cleaners (
    id          SERIAL PRIMARY KEY,
    employee_no VARCHAR(20)  NOT NULL UNIQUE,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(20),
    department  VARCHAR(100) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Stock going out to cleaners. Rows are never deleted, so history stays complete.
CREATE TABLE IF NOT EXISTS issuances (
    id          SERIAL PRIMARY KEY,
    material_id INTEGER NOT NULL REFERENCES materials (id) ON DELETE RESTRICT,
    cleaner_id  INTEGER NOT NULL REFERENCES cleaners (id) ON DELETE RESTRICT,
    quantity    INTEGER NOT NULL CHECK (quantity > 0),
    issued_by   INTEGER REFERENCES users (id),
    issued_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    notes       VARCHAR(255)
);

-- Stock coming in from suppliers.
CREATE TABLE IF NOT EXISTS stock_receipts (
    id          SERIAL PRIMARY KEY,
    material_id INTEGER NOT NULL REFERENCES materials (id) ON DELETE RESTRICT,
    supplier_id INTEGER REFERENCES suppliers (id) ON DELETE SET NULL,
    quantity    INTEGER NOT NULL CHECK (quantity > 0),
    received_by INTEGER REFERENCES users (id),
    received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    reference   VARCHAR(60)
);

CREATE INDEX IF NOT EXISTS ix_issuances_issued_at ON issuances (issued_at);
CREATE INDEX IF NOT EXISTS ix_issuances_material ON issuances (material_id);
CREATE INDEX IF NOT EXISTS ix_issuances_cleaner ON issuances (cleaner_id);
CREATE INDEX IF NOT EXISTS ix_receipts_material ON stock_receipts (material_id);

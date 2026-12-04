-- 1. Clients & Accounts (combined into 1 table for simplicity)
CREATE TABLE clients (
    account_number VARCHAR(14) PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) UNIQUE NOT NULL,
    age            INT NOT NULL CHECK (age >= 18),
    salary         NUMERIC(12, 2) NOT NULL CHECK (salary >= 0),
    password       VARCHAR(255) NOT NULL,
    balance        NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Transactions (used for the bank statement / relevé de compte)
CREATE TABLE transactions (
    id             SERIAL PRIMARY KEY,
    account_number VARCHAR(14) NOT NULL REFERENCES clients(account_number) ON DELETE CASCADE,
    type           VARCHAR(20) NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAW', 'TRANSFER_IN', 'TRANSFER_OUT')),
    amount         NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    description    VARCHAR(255),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Credit / Loan Requests
CREATE TABLE loans (
    id              SERIAL PRIMARY KEY,
    account_number  VARCHAR(14) NOT NULL REFERENCES clients(account_number) ON DELETE CASCADE,
    amount          NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    duration_months INT NOT NULL CHECK (duration_months > 0),
    monthly_payment NUMERIC(12, 2) NOT NULL,
    status          VARCHAR(20) NOT NULL CHECK (status IN ('APPROVED', 'REJECTED')),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


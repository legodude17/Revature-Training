CREATE DATABASE IF NOT EXISTS banking_db;

USE banking_db;

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    phone_number VARCHAR(15),
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number BIGINT PRIMARY KEY,
    customer_id INT,
    account_type VARCHAR(20),
    balance DECIMAL(12, 2),
    created_date DATE,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CHECK (account_type in ('Savings', 'Current'))
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT PRIMARY KEY,
    account_number BIGINT,
    transaction_type VARCHAR(10),
    amount DECIMAL(12, 2),
    transaction_reference VARCHAR(50),
    transaction_date TIMESTAMP,
    CHECK (transaction_type in ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
);
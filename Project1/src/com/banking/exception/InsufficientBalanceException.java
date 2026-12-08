package com.banking.exception;

public class InsufficientBalanceException extends BankingException {
    public InsufficientBalanceException() {
        super("Insufficient balance.");
    }

    public InsufficientBalanceException(String message) {
        super(message);
    }
}

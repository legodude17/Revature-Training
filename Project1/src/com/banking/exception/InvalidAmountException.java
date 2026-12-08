package com.banking.exception;

public class InvalidAmountException extends BankingException {

    public InvalidAmountException() {
        super("Invalid amount.");
    }

    public InvalidAmountException(String message) {
        super(message);
    }
    
}

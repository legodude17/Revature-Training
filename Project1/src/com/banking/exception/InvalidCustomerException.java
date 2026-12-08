package com.banking.exception;

public class InvalidCustomerException extends BankingException {

    public InvalidCustomerException() {
        super("Invalid customer.");
    }

    public InvalidCustomerException(String message) {
        super(message);
    }
    
}

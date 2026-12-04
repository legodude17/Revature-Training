package com.banking.exception;

public class InvalidCustomerException extends Exception {

    public InvalidCustomerException() {
        super("Invalid customer.");
    }

    public InvalidCustomerException(String message) {
        super(message);
    }
    
}

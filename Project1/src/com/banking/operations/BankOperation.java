package com.banking.operations;

import java.util.Scanner;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.exception.InvalidCustomerException;

public abstract class BankOperation {
    public abstract void getInput(Scanner sc);

    public abstract void execute(DBConnection conn) throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException;
}

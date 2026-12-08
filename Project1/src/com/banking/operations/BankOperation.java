package com.banking.operations;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.exception.InvalidCustomerException;
import com.banking.utility.InputUtility;

public abstract class BankOperation {
    public abstract void getInput(InputUtility input);

    public abstract void execute(DBConnection conn) throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException;
}

package com.banking.operations;

import com.banking.database.DBConnection;
import com.banking.exception.BankingException;
import com.banking.exception.DatabaseException;
import com.banking.utility.InputUtility;

public abstract class BankOperation {
    public abstract void getInput(InputUtility input);

    public abstract void execute(DBConnection conn) throws BankingException, DatabaseException;
}

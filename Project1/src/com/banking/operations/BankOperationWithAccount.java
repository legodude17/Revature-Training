package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.utility.AccountNumberGenerator;
import com.banking.utility.InputUtility;

public abstract class BankOperationWithAccount extends BankOperation {
    protected long accountNumber;

    @Override 
    public void getInput(InputUtility input) {
        accountNumber = input.nextLong("Enter your account number");
    }

    @Override 
    public void execute(DBConnection conn) throws InvalidAccountException, InsufficientBalanceException, DatabaseException, InvalidAmountException {
        Account account = conn.queryAccount(accountNumber);
        if (account == null) {
            throw new InvalidAccountException("Invalid account number");
        }

        execute_inner(conn, account);
    }

    protected abstract void execute_inner(DBConnection conn, Account account) throws InsufficientBalanceException, DatabaseException, InvalidAmountException;

    protected void addTransaction(DBConnection conn, BigDecimal amount, TransactionType type) throws DatabaseException {
        Transaction newTransaction = new Transaction(
                (int) AccountNumberGenerator.generateAccountNumber(),
                accountNumber,
                type,
                amount,
                null,
                Timestamp.from(Instant.now()));

        conn.insertTransaction(newTransaction);
    }
}

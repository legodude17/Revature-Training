package com.banking.operations;

import java.util.Scanner;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.TransactionType;
import com.banking.utility.InputUtility;

public class DepositOperation extends BankOperationWithAccount {
    private double depositAmount;

    @Override
    public void getInput(InputUtility input) {
        super.getInput(input);
        depositAmount = input.nextDouble("Enter the amount to deposit");
    }

    @Override
    protected void execute_inner(DBConnection conn, Account account) throws DatabaseException, InvalidAmountException {
        if (depositAmount <= 0) {
            throw new InvalidAmountException("Can only deposit a positive amount.");
        }

        account.balance += depositAmount;
        conn.updateAccount(account);
        addTransaction(conn, depositAmount, TransactionType.DEPOSIT);
    }
}

package com.banking.operations;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.TransactionType;
import com.banking.utility.InputUtility;

public class WithdrawOperation extends BankOperationWithAccount {
        private double withdrawAmount;

    @Override
    public void getInput(InputUtility input) {
        super.getInput(input);
        withdrawAmount = input.nextDouble("Enter the amount to withdraw");
    }

    @Override
    protected void execute_inner(DBConnection conn, Account account) throws InsufficientBalanceException, DatabaseException, InvalidAmountException {
        if (withdrawAmount <= 0) {
            throw new InvalidAmountException("Can only withdraw a positive amount.");
        }

        if (account.balance < withdrawAmount) {
            throw new InsufficientBalanceException("Insufficient funds.");
        }

        account.balance -= withdrawAmount;
        conn.updateAccount(account);
        addTransaction(conn, withdrawAmount, TransactionType.WITHDRAWAL);
    }
}

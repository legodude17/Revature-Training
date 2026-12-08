package com.banking.operations;

import java.util.Scanner;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.TransactionType;

public class WithdrawOperation extends BankOperationWithAccount {
        private double withdrawAmount;

    @Override
    public void getInput(Scanner sc) {
        super.getInput(sc);
        System.out.print("Enter the amount to withdraw: ");
        withdrawAmount = sc.nextDouble();
        sc.nextLine();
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

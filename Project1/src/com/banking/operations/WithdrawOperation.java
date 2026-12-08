package com.banking.operations;

import java.math.BigDecimal;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.TransactionType;
import com.banking.utility.InputUtility;

public class WithdrawOperation extends BankOperationWithAccount {
        private BigDecimal withdrawAmount;

    @Override
    public void getInput(InputUtility input) {
        super.getInput(input);
        withdrawAmount = input.nextBigDecimal("Enter the amount to withdraw");
    }

    @Override
    protected void execute_inner(DBConnection conn, Account account) throws InsufficientBalanceException, DatabaseException, InvalidAmountException {
        if (withdrawAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Can only withdraw a positive amount.");
        }

        if (account.balance.compareTo(withdrawAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient funds.");
        }

        account.balance = account.balance.subtract(withdrawAmount);
        conn.updateAccount(account);
        addTransaction(conn, withdrawAmount, TransactionType.WITHDRAWAL);
    }
}

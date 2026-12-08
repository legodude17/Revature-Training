package com.banking.operations;

import java.math.BigDecimal;
import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.TransactionType;
import com.banking.utility.InputUtility;

public class DepositOperation extends BankOperationWithAccount {
    private BigDecimal depositAmount;

    @Override
    public void getInput(InputUtility input) {
        super.getInput(input);
        depositAmount = input.nextBigDecimal("Enter the amount to deposit");
    }

    @Override
    protected void execute_inner(DBConnection conn, Account account) throws DatabaseException, InvalidAmountException {
        if (depositAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Can only deposit a positive amount.");
        }

        account.balance = account.balance.add(depositAmount);
        conn.updateAccount(account);
        addTransaction(conn, depositAmount, TransactionType.DEPOSIT);
    }
}

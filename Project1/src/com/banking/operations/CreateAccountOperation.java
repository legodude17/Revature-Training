package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InvalidCustomerException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.SavingsAccount;
import com.banking.utility.AccountNumberGenerator;
import com.banking.utility.InputUtility;

public class CreateAccountOperation extends BankOperation {
    private int customerId;
    private boolean accountType;

    @Override
    public void getInput(InputUtility input) {
        customerId = input.nextInt("Customer ID");
        accountType = input.nextBoolean("Current account? (True for current account, false for savings account) ");
    }

    @Override
    public void execute(DBConnection conn) throws DatabaseException, InvalidCustomerException {
        if (conn.queryCustomer(customerId) == null) {
            throw new InvalidCustomerException("Customer does not exist.");
        }
        Account newAccount;
        long accountNumber = AccountNumberGenerator.generateAccountNumber();
        if (accountType) {
            newAccount = new CurrentAccount(accountNumber, customerId, BigDecimal.ZERO, Date.valueOf(LocalDate.now()));
        } else {
            newAccount = new SavingsAccount(accountNumber, customerId, BigDecimal.ZERO, Date.valueOf(LocalDate.now()));
        }

        conn.insertAccount(newAccount);

        System.out.println("Account " + newAccount.account_number + " created.");
    }
}

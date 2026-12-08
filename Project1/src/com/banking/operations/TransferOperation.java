package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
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

public class TransferOperation extends BankOperation {
    private long fromAccountNum;
    private long toAccountNum;
    private BigDecimal amount;

    @Override
    public void getInput(InputUtility input) {
        fromAccountNum = input.nextLong("Enter the sender account number");
        toAccountNum = input.nextLong("Enter the reciever account number");
        amount = input.nextBigDecimal("Enter the amount to transfer");
    }

    @Override
    public void execute(DBConnection conn) throws InvalidAccountException, InsufficientBalanceException, DatabaseException, InvalidAmountException {
        Account fromAccount = conn.queryAccount(fromAccountNum);
        if (fromAccount == null) {
            throw new InvalidAccountException("Invalid sender account.");
        }

        Account toAccount = conn.queryAccount(toAccountNum);
        if (toAccount == null) {
            throw new InvalidAccountException("Invalid reciever account");
        }

        if (fromAccountNum == toAccountNum) {
            throw new InvalidAccountException("Cannot transfer between the same account.");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Can only transfer positive amount.");
        }

        if (fromAccount.balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Sender account has insufficient funds.");
        }

        fromAccount.balance = fromAccount.balance.subtract(amount);
        toAccount.balance = toAccount.balance.add(amount);
        conn.updateAccount(fromAccount);
        conn.updateAccount(toAccount);

        String reference = UUID.randomUUID().toString();
        Timestamp now = Timestamp.from(Instant.now());
        conn.insertTransaction(new Transaction(
                (int) AccountNumberGenerator.generateAccountNumber(), fromAccountNum, TransactionType.TRANSFER, amount.negate(), reference, now));
        conn.insertTransaction(new Transaction(
                (int) AccountNumberGenerator.generateAccountNumber(), toAccountNum, TransactionType.TRANSFER, amount, reference, now));
        System.out.printf("Transferred %.2f from %d to %d. Ref: %s%n", amount, fromAccountNum, toAccountNum, reference);
    }
}

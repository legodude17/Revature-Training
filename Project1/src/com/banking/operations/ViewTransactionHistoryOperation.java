package com.banking.operations;

import java.math.BigDecimal;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

public class ViewTransactionHistoryOperation extends BankOperationWithAccount {
    @Override
    protected void execute_inner(DBConnection conn, Account account) throws DatabaseException {
        var transactions = conn.queryTransactionsByAccount(accountNumber);
        for (Transaction transaction : transactions) {
            System.out.println("Date: " + transaction.date);
            System.out.println("Type: " + transaction.type);
            System.out.println("Amount: " + transaction.amount);
            if (transaction.reference != null) {
                System.out.println("Ref: " + transaction.reference);
            }
            System.out.println();
        }

        BigDecimal totalIn = transactions.stream()
            .filter(t -> t.type == TransactionType.DEPOSIT)
            .map(t -> t.amount)
            .reduce(BigDecimal.ZERO, BigDecimal::add, BigDecimal::add);

        BigDecimal totalOut = transactions.stream()
            .filter(t -> t.type == TransactionType.WITHDRAWAL)
            .map(t -> t.amount)
            .reduce(BigDecimal.ZERO, BigDecimal::add, BigDecimal::add);

        for (Transaction t : transactions) {
            if (t.type != TransactionType.TRANSFER) continue;
            if (t.amount.compareTo(BigDecimal.ZERO) > 0) {
                totalIn = totalIn.add(t.amount);
            } else {
                totalOut = totalOut.add(t.amount.negate());
            }
        }

        System.out.println("Total In: " + totalIn + " | Total Out: " + totalOut + " | Net Change: " + totalIn.subtract(totalOut));
    }
}

package com.banking.operations;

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

        double totalIn = transactions.stream()
            .filter(t -> t.type == TransactionType.DEPOSIT)
            .mapToDouble(t -> t.amount)
            .sum();

        double totalOut = transactions.stream()
            .filter(t -> t.type == TransactionType.WITHDRAWAL)
            .mapToDouble(t -> t.amount)
            .sum();

        for (Transaction t : transactions) {
            if (t.type != TransactionType.TRANSFER) continue;
            if (t.amount > 0) {
                totalIn += t.amount;
            } else {
                totalOut -= t.amount;
            }
        }

        System.out.println("Total In: " + totalIn + " | Total Out: " + totalOut + " | Net Change: " + (totalIn - totalOut));
    }
}

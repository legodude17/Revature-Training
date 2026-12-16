package com.banking.operations;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

public class ViewTransactionHistoryOperation extends BankOperationWithAccount {
    @Override
    protected void execute_inner(DBConnection conn, Account account) throws DatabaseException {
        var transactions = conn.queryTransactionsByAccount(accountNumber);
        var time = DateTimeFormatter.ISO_LOCAL_TIME;
        var date = DateTimeFormatter.ISO_DATE;
        for (Transaction transaction : transactions) {
            switch (transaction.type) {
                case DEPOSIT:
                    System.out.println("You deposited $" + transaction.amount + " into " + transaction.account_number + " at " + transaction.date.format(time) + " on " + transaction.date.format(date) + ".");
                    break;
                case TRANSFER:
                    var sides = conn.queryTransactionsByReference(transaction.reference);
                    Transaction send, recieve;
                    if (sides.get(0).amount.compareTo(BigDecimal.ZERO) > 0) {
                        send = sides.get(1);
                        recieve = sides.get(0);
                    } else {
                        send = sides.get(0);
                        recieve = sides.get(1);
                    }
                    if (send.equals(transaction)) {
                        System.out.println("You sent $" + recieve.amount + " from " + send.account_number + " to " + recieve.account_number + " at " + transaction.date.format(time) + " on " + transaction.date.format(date) + ".");
                    } else {
                        System.out.println("You recieved $" + recieve.amount + " in " + recieve.account_number + " from " + send.account_number + " at " + transaction.date.format(time) + " on " + transaction.date.format(date) + ".");
                    }
                    break;
                case WITHDRAWAL:
                    System.out.println("You withdrew $" + transaction.amount + " from " + transaction.account_number + " " + transaction.date.format(time) + " on " + transaction.date.format(date) + ".");
                    break;
                default:
                    System.out.println("Invalid transaction. Please contact support.");
                    break;
            }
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

package com.banking.database;

import com.banking.exception.DatabaseException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Placeholder data layer. Currently backed by in-memory lists; will later be
 * replaced with a real database connection while keeping the same method signatures.
 */
public class DBConnection {
    public DBConnection() { }

    public void close() { }

    private Connection getConnection() {
        String url, user, pswd;
        try (var in = new FileInputStream("db.cfg"); Scanner sc = new Scanner(in);) {
            url = sc.nextLine();
            user = sc.nextLine();
            pswd = sc.nextLine();
        } catch (FileNotFoundException e) {
            throw new DatabaseException(e);
        } catch (IOException e) {
            throw new DatabaseException(e);
        }
        try {
            return DriverManager.getConnection(url, user, pswd);
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    // ---------- Account ----------

    public void insertAccount(Account account) {
        String sql = "INSERT INTO accounts VALUES (?, ?, ?, ?, ?);";

        try (var conn = getConnection(); var stmt = conn.prepareStatement(sql);) {
            stmt.setLong(1, account.account_number);
            stmt.setInt(2, account.customer_id);
            stmt.setString(3, account.getType());
            stmt.setDouble(4, account.balance);
            stmt.setDate(5, account.created_date);
            if (stmt.executeUpdate() != 1) {
                throw new DatabaseException("Update did not change 1 row!");
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    public Account queryAccount(long accountNumber) {
        for (Account a : accounts) {
            if (a.account_number == accountNumber) return a;
        }
        return null;
    }

    public List<Account> queryAccountsByCustomer(int customerId) {
        List<Account> result = new ArrayList<>();
        for (Account a : accounts) {
            if (a.customer_id == customerId) result.add(a);
        }
        return result;
    }

    public List<Account> queryAllAccounts() {
        return new ArrayList<>(accounts);
    }

    public boolean deleteAccount(long accountNumber) {
        return accounts.removeIf(a -> a.account_number == accountNumber);
    }

    // ---------- Customer ----------

    public void insertCustomer(Customer customer) {
        customers.add(customer);
    }

    public Customer queryCustomer(int id) {
        for (Customer c : customers) {
            if (c.id == id) return c;
        }
        return null;
    }

    public List<Customer> queryAllCustomers() {
        return new ArrayList<>(customers);
    }

    public boolean deleteCustomer(int id) {
        return customers.removeIf(c -> c.id == id);
    }

    // ---------- Transaction ----------

    public void insertTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public Transaction queryTransaction(int id) {
        for (Transaction t : transactions) {
            if (t.id == id) return t;
        }
        return null;
    }

    public List<Transaction> queryTransactionsByAccount(long accountNumber) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.account_number == accountNumber) result.add(t);
        }
        return result;
    }

    public List<Transaction> queryAllTransactions() {
        return new ArrayList<>(transactions);
    }

    public boolean deleteTransaction(int id) {
        return transactions.removeIf(t -> t.id == id);
    }
}

package com.banking.database;

import com.banking.exception.DatabaseException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Placeholder data layer. Currently backed by in-memory lists; will later be
 * replaced with a real database connection while keeping the same method signatures.
 */
public class DBConnection implements AutoCloseable {
    private Connection conn;

    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);

    /**
     * Creates a connection to the main database by reading from db.cfg
     * @throws DatabaseException Could contain FileNotFoundException if the db.cfg file isn't found, IOException is reading db.cfg fails, or SQLException is creating the connection or setting autocommit to false fails
     */
    public DBConnection() throws DatabaseException {
        String url, user, pswd;
        logger.info("Initializing connection");
        try (var in = ClassLoader.getSystemResourceAsStream("db.cfg"); var sc = new Scanner(in)) {
            url = sc.nextLine();
            user = sc.nextLine();
            pswd = sc.nextLine();
        } catch (IOException e) {
            logger.error("Failed to read config file", e);
            throw new DatabaseException(e);
        }
        try {
            this.conn = DriverManager.getConnection(url, user, pswd);
            this.conn.setAutoCommit(false);
        } catch (SQLException e) {
            logger.error("Failed to set up connection", e);
            throw new DatabaseException(e);
        }
    }

    /**
     * Creates a DBConnection from an existing JDBC Connection
     * @param conn An existing connection
     * @throws DatabaseException If setting autocommit to false fails
     */
    public DBConnection(Connection conn) throws DatabaseException {
        this.conn = conn;
        try {
            this.conn.setAutoCommit(false);
        } catch (SQLException e) {
            logger.error("Failed to set up existing connection", e);
            throw new DatabaseException(e);
        }
    }

    public void commit() throws DatabaseException {
        logger.info("Comitting changes");
        try {
            conn.commit();
        } catch (SQLException e) {
            logger.error("Failed to commit changes", e);
            throw new DatabaseException(e);
        }
    }

    public void rollback() throws DatabaseException {
        logger.info("Rolling back changes");
        try {
            conn.rollback();
        } catch (SQLException e) {
            logger.error("Failed to roll back changes", e);
            throw new DatabaseException(e);
        }
    }

    public void close() throws DatabaseException { 
        logger.info("Closing database connection");
        try {
            conn.close();
        } catch (SQLException e) {
            logger.error("Failed to close database connection", e);
            throw new DatabaseException(e);
        }
    }

    // ---------- Account ----------

    public void insertAccount(Account account) throws DatabaseException {
        String sql = "INSERT INTO accounts VALUES (?, ?, ?, ?, ?);";

        logger.info("Inserting account");

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setLong(1, account.account_number);
            stmt.setInt(2, account.customer_id);
            stmt.setString(3, account.getType());
            stmt.setBigDecimal(4, account.balance);
            stmt.setDate(5, Date.valueOf(account.created_date));
            logger.debug("SQL: {}", stmt);
            if (stmt.executeUpdate() != 1) {
                logger.error("Update did not change 1 row!");
                throw new DatabaseException("Update did not change 1 row!");
            }
        } catch (SQLException e) {
            logger.error("Failed to insert account", e);
            throw new DatabaseException(e);
        }
    }

    public Account queryAccount(long accountNumber) throws DatabaseException {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        logger.info("Querying account {}", accountNumber);

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setLong(1, accountNumber);
            logger.debug("SQL: {}", stmt);
            try (ResultSet result = stmt.executeQuery();) {
                if (result.next()) {
                    return accountFromRow(result);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query account", e);
            throw new DatabaseException(e);
        }
    }

    public void updateAccount(Account account) throws DatabaseException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        logger.info("Updating account");

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setBigDecimal(1, account.balance);
            stmt.setLong(2, account.account_number);
            logger.debug("SQL: {}", stmt);
            if (stmt.executeUpdate() != 1) {
                logger.error("Update did not effect 1 row.");
                throw new DatabaseException("Update did not effect 1 row.");
            }
        } catch (SQLException e) {
            logger.error("Failed to update account", e);
            throw new DatabaseException(e);
        }
    }

    private Account accountFromRow(ResultSet result) throws DatabaseException {
        try {
            switch (result.getString("account_type")) {
                case "Current":
                    return new CurrentAccount(result.getLong("account_number"), result.getInt("customer_id"), result.getBigDecimal("balance"), result.getDate("created_date").toLocalDate());
                case "Savings":
                    return new SavingsAccount(result.getLong("account_number"), result.getInt("customer_id"), result.getBigDecimal("balance"), result.getDate("created_date").toLocalDate());
                default:
                    throw new DatabaseException("Invalid account type.");
            }
        } catch (SQLException e) {
            logger.error("Failed to parse account from row", e);
            throw new DatabaseException(e);
        }
    }

    public List<Account> queryAccountsByCustomer(int customerId) throws DatabaseException {
        String sql = "SELECT * FROM accounts WHERE customer_id = ?";

        logger.info("Querying accounts for customer {}", customerId);

        List<Account> accounts = new ArrayList<>();
        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setLong(1, customerId);
            logger.debug("SQL: {}", stmt);
            try (ResultSet result = stmt.executeQuery();) {
                while (result.next()) {
                    accounts.add(accountFromRow(result));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query accounts by customer", e);
            throw new DatabaseException(e);
        }
        return accounts;
    }

    public List<Account> queryAllAccounts() throws DatabaseException {
        String sql = "SELECT * FROM accounts";

        logger.info("Querying all accounts");

        List<Account> accounts = new ArrayList<>();
        try (var stmt = conn.createStatement();) {
            logger.debug("SQL: {}", sql);
            try (ResultSet result = stmt.executeQuery(sql);) {
                while (result.next()) {
                    accounts.add(accountFromRow(result));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query all accounts", e);
            throw new DatabaseException(e);
        }
        return accounts;
    }

    public boolean deleteAccount(long accountNumber) throws DatabaseException {
        String sql = "DELETE FROM accounts WHERE account_number = ?;";

        logger.info("Deleting account {}", accountNumber);

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setLong(1, accountNumber);
            logger.debug("SQL: {}", stmt);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            logger.error("Failed to delete account", e);
            throw new DatabaseException(e);
        }
    }

    // ---------- Customer ----------

    public void insertCustomer(Customer customer) throws DatabaseException {
        String sql = "INSERT INTO customers VALUES (?, ?, ?, ?);";

        logger.info("Inserting customer");

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setInt(1, customer.id);
            stmt.setString(2, customer.name);
            stmt.setString(3, customer.email);
            stmt.setString(4, customer.phone);
            logger.debug("SQL: {}", stmt);
            if (stmt.executeUpdate() != 1) {
                logger.error("Update did not change 1 row!");
                throw new DatabaseException("Update did not change 1 row!");
            }
        } catch (SQLException e) {
            logger.error("Failed to insert customer", e);
            throw new DatabaseException(e);
        }
    }

    public Customer queryCustomer(int id) throws DatabaseException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        logger.info("Querying customer {}", id);

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setInt(1, id);
            logger.debug("SQL: {}", stmt);
            try (ResultSet result = stmt.executeQuery();) {
                if (result.next()) {
                    return customerFromRow(result);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query customer", e);
            throw new DatabaseException(e);
        }
    }

    private Customer customerFromRow(ResultSet result) throws DatabaseException {
        try {
            return new Customer(result.getInt("customer_id"), result.getString("customer_name"), result.getString("email"), result.getString("phone_number"));
        } catch (SQLException e) {
            logger.error("Failed to parse customer row", e);
            throw new DatabaseException(e);
        }
    }

    public Customer queryCustomerByEmail(String email) throws DatabaseException {
        String sql = "SELECT * FROM customers WHERE email = ?;";

        logger.info("Querying customer with email {}", email);

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setString(1, email);
            logger.debug("SQL: {}", stmt);
            try (ResultSet result = stmt.executeQuery();) {
                if (result.next()) {
                    return customerFromRow(result);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query customer", e);
            throw new DatabaseException(e);
        }
    }

    public List<Customer> queryAllCustomers() throws DatabaseException {
        String sql = "SELECT * FROM customers";

        logger.info("Querying all customers");

        List<Customer> customers = new ArrayList<>();
        try (var stmt = conn.createStatement();) {
            logger.debug("SQL: {}", sql);
            try (ResultSet result = stmt.executeQuery(sql);) {
                while (result.next()) {
                    customers.add(customerFromRow(result));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query all customers", e);
            throw new DatabaseException(e);
        }
        return customers;
    }

    public boolean deleteCustomer(int id) throws DatabaseException {
        String sql = "DELETE FROM customers WHERE customer_id = ?;";

        logger.info("Deleting customer {}", id);

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setInt(1, id);
            logger.debug("SQL: {}", stmt);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            logger.error("Failed to delete customer", e);
            throw new DatabaseException(e);
        }
    }

    // ---------- Transaction ----------

    public void insertTransaction(Transaction transaction) throws DatabaseException {
        String sql = "INSERT INTO transactions VALUES (?, ?, ?, ?, ?, ?);";

        logger.info("Inserting transaction");

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setInt(1, transaction.id);
            stmt.setLong(2, transaction.account_number);
            stmt.setString(3, transaction.type.toString());
            stmt.setBigDecimal(4, transaction.amount);
            stmt.setString(5, transaction.reference);
            stmt.setTimestamp(6, Timestamp.valueOf(transaction.date));
            logger.debug("SQL: {}", stmt);
            if (stmt.executeUpdate() != 1) {
                logger.error("Update did not change 1 row!");
                throw new DatabaseException("Update did not change 1 row!");
            }
        } catch (SQLException e) {
            logger.error("Failed to insert transaction", e);
            throw new DatabaseException(e);
        }
    }

    public Transaction queryTransaction(int id) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";

        logger.info("Querying transaction {}", id);

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setInt(1, id);
            logger.debug("SQL: {}", stmt);
            try (ResultSet result = stmt.executeQuery();) {
                if (result.next()) {
                    return transactionFromRow(result);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query transaction", e);
            throw new DatabaseException(e);
        }
    }

    private Transaction transactionFromRow(ResultSet result) throws DatabaseException {
        try {
            TransactionType type;
            switch (result.getString("transaction_type")) {
                case "DEPOSIT":
                    type = TransactionType.DEPOSIT;
                    break;
                case "WITHDRAWAL":
                    type = TransactionType.WITHDRAWAL;
                    break;
                case "TRANSFER":
                    type = TransactionType.TRANSFER;
                    break;
                default:
                    throw new DatabaseException("Unknown transaction type.");
            }
            return new Transaction(result.getInt("transaction_id"), result.getLong("account_number"), type, result.getBigDecimal("amount"), result.getString("transaction_reference"), result.getTimestamp("transaction_date").toLocalDateTime());
        } catch (SQLException e) {
            logger.error("Failed to parse transaction row", e);
            throw new DatabaseException(e);
        }
    }

    public List<Transaction> queryTransactionsByAccount(long accountNumber) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date ASC";

        logger.info("Querying transactions for account {}", accountNumber);

        List<Transaction> transactions = new ArrayList<>();
        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setLong(1, accountNumber);
            logger.debug("SQL: {}", stmt);
            try (ResultSet result = stmt.executeQuery();) {
                while (result.next()) {
                    transactions.add(transactionFromRow(result));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query transactions by account", e);
            throw new DatabaseException(e);
        }
        return transactions;
    }

    public List<Transaction> queryTransactionsByReference(String reference) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE transaction_reference = ?";

        logger.info("Querying transactions for reference {}", reference);

        List<Transaction> transactions = new ArrayList<>();
        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setString(1, reference);
            logger.debug("SQL: {}", stmt);
            try (ResultSet result = stmt.executeQuery();) {
                while (result.next()) {
                    transactions.add(transactionFromRow(result));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query transactions by account", e);
            throw new DatabaseException(e);
        }
        return transactions;
    }

    public List<Transaction> queryAllTransactions() throws DatabaseException {
        String sql = "SELECT * FROM transactions";

        logger.info("Querying all transactions");

        List<Transaction> transactions = new ArrayList<>();
        try (var stmt = conn.createStatement();) {
            logger.debug("SQL: {}", sql);
            try (ResultSet result = stmt.executeQuery(sql);) {
                while (result.next()) {
                    transactions.add(transactionFromRow(result));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to query all transactions", e);
            throw new DatabaseException(e);
        }
        return transactions;
    }

    public boolean deleteTransaction(int id) throws DatabaseException {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?;";

        logger.info("Deleting transaction {}", id);

        try (var stmt = conn.prepareStatement(sql);) {
            stmt.setInt(1, id);
            logger.debug("SQL: {}", stmt);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            logger.error("Failed to delete transaction", e);
            throw new DatabaseException(e);
        }
    }
}

package com.banking.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.banking.exception.DatabaseException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

/**
 * Tests DBConnection against an in-memory H2 database, so the real SQL runs
 * without needing db.cfg or a MySQL server. The DBConnection constructor reads
 * db.cfg, so it is bypassed and the private JDBC connection is injected instead.
 */
public class DBConnectionTest {
    private static final LocalDate DAY = LocalDate.parse("2026-01-02");
    private static final LocalDateTime TS = LocalDateTime.parse("2026-01-02T03:04:05");

    private Connection jdbc;
    private DBConnection db;

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    @BeforeEach
    void setup() throws Exception {
        jdbc = DriverManager.getConnection("jdbc:h2:mem:" + UUID.randomUUID());
        jdbc.setAutoCommit(false);
        try (Statement s = jdbc.createStatement()) {
            s.execute("CREATE TABLE customers (customer_id INT PRIMARY KEY, customer_name VARCHAR(100), "
                    + "email VARCHAR(100), phone_number VARCHAR(30))");
            s.execute("CREATE TABLE accounts (account_number BIGINT PRIMARY KEY, customer_id INT, "
                    + "account_type VARCHAR(20), balance DECIMAL(12, 2), created_date DATE)");
            s.execute("CREATE TABLE transactions (transaction_id INT PRIMARY KEY, account_number BIGINT, "
                    + "transaction_type VARCHAR(20), amount DECIMAL(12, 2), transaction_reference VARCHAR(100), "
                    + "transaction_date TIMESTAMP)");
        }
        jdbc.commit();
        db = new DBConnection(jdbc);
    }

    @AfterEach
    void teardown() throws SQLException {
        jdbc.close();
    }

    /** A DBConnection whose statements report that zero rows were changed. */
    private static DBConnection dbUpdatingNoRows() throws Exception {
        Connection c = mock(Connection.class);
        PreparedStatement stmt = mock(PreparedStatement.class);
        when(c.prepareStatement(org.mockito.ArgumentMatchers.anyString())).thenReturn(stmt);
        when(stmt.executeUpdate()).thenReturn(0);
        return new DBConnection(c);
    }

    private void rawUpdate(String sql) throws SQLException {
        try (Statement s = jdbc.createStatement()) {
            s.executeUpdate(sql);
        }
    }

    // ---------- commit / rollback / close ----------

    @Test
    void testRollbackDiscardsChanges() throws Exception {
        db.insertCustomer(new Customer(1, "John", "john@mail.com", "111"));
        db.rollback();
        assertNull(db.queryCustomer(1));
    }

    @Test
    void testCommitKeepsChanges() throws Exception {
        db.insertCustomer(new Customer(1, "John", "john@mail.com", "111"));
        db.commit();
        db.rollback();
        assertEquals(new Customer(1, "John", "john@mail.com", "111"), db.queryCustomer(1));
    }

    @Test
    void testClose() throws Exception {
        db.close();
        assertTrue(jdbc.isClosed());
    }

    @Test
    void testCommitRollbackCloseFailuresAreWrapped() throws Exception {
        // Closing an already-closed JDBC connection is a no-op, so use a connection that fails on every call
        Connection failing = mock(Connection.class);
        org.mockito.Mockito.doThrow(new SQLException("boom")).when(failing).commit();
        org.mockito.Mockito.doThrow(new SQLException("boom")).when(failing).rollback();
        org.mockito.Mockito.doThrow(new SQLException("boom")).when(failing).close();
        DBConnection d = new DBConnection(failing);

        assertThrows(DatabaseException.class, () -> d.commit());
        assertThrows(DatabaseException.class, () -> d.rollback());
        assertThrows(DatabaseException.class, () -> d.close());
    }

    // ---------- accounts ----------

    @Test
    void testInsertAndQueryCurrentAccount() throws Exception {
        Account a = new CurrentAccount(100, 1, bd("25.50"), DAY);
        db.insertAccount(a);
        Account result = db.queryAccount(100);
        assertTrue(result instanceof CurrentAccount);
        assertEquals(a, result);
    }

    @Test
    void testInsertAndQuerySavingsAccount() throws Exception {
        Account a = new SavingsAccount(101, 1, bd("10.00"), DAY);
        db.insertAccount(a);
        Account result = db.queryAccount(101);
        assertTrue(result instanceof SavingsAccount);
        assertEquals(a, result);
    }

    @Test
    void testQueryAccountNotFound() throws Exception {
        assertNull(db.queryAccount(999));
    }

    @Test
    void testInsertDuplicateAccount() throws Exception {
        db.insertAccount(new CurrentAccount(100, 1, bd("0.00"), DAY));
        assertThrows(DatabaseException.class, () -> db.insertAccount(new CurrentAccount(100, 1, bd("0.00"), DAY)));
    }

    @Test
    void testInsertAccountChangingNoRows() throws Exception {
        DBConnection d = dbUpdatingNoRows();
        assertThrows(DatabaseException.class, () -> d.insertAccount(new CurrentAccount(1, 1, bd("0.00"), DAY)));
    }

    @Test
    void testUpdateAccount() throws Exception {
        Account a = new CurrentAccount(100, 1, bd("25.00"), DAY);
        db.insertAccount(a);
        a.balance = bd("80.00");
        db.updateAccount(a);
        assertEquals(bd("80.00"), db.queryAccount(100).balance);
    }

    @Test
    void testUpdateMissingAccount() throws Exception {
        assertThrows(DatabaseException.class, () -> db.updateAccount(new CurrentAccount(999, 1, bd("5.00"), DAY)));
    }

    @Test
    void testQueryAccountsByCustomer() throws Exception {
        db.insertAccount(new CurrentAccount(100, 1, bd("0.00"), DAY));
        db.insertAccount(new SavingsAccount(101, 1, bd("0.00"), DAY));
        db.insertAccount(new CurrentAccount(102, 2, bd("0.00"), DAY));

        assertEquals(2, db.queryAccountsByCustomer(1).size());
        assertEquals(1, db.queryAccountsByCustomer(2).size());
        assertTrue(db.queryAccountsByCustomer(3).isEmpty());
    }

    @Test
    void testQueryAllAccounts() throws Exception {
        assertTrue(db.queryAllAccounts().isEmpty());
        db.insertAccount(new CurrentAccount(100, 1, bd("0.00"), DAY));
        db.insertAccount(new SavingsAccount(101, 2, bd("0.00"), DAY));
        assertEquals(2, db.queryAllAccounts().size());
    }

    @Test
    void testDeleteAccount() throws Exception {
        db.insertAccount(new CurrentAccount(100, 1, bd("0.00"), DAY));
        assertTrue(db.deleteAccount(100));
        assertNull(db.queryAccount(100));
        assertFalse(db.deleteAccount(100));
    }

    @Test
    void testInvalidAccountTypeInDatabase() throws Exception {
        rawUpdate("INSERT INTO accounts VALUES (100, 1, 'Bogus', 0, '2026-01-02')");
        assertThrows(DatabaseException.class, () -> db.queryAccount(100));
        assertThrows(DatabaseException.class, () -> db.queryAccountsByCustomer(1));
        assertThrows(DatabaseException.class, () -> db.queryAllAccounts());
    }

    @Test
    void testAccountMethodsWrapSqlFailures() throws Exception {
        jdbc.close();
        Account a = new CurrentAccount(100, 1, bd("0.00"), DAY);
        assertThrows(DatabaseException.class, () -> db.insertAccount(a));
        assertThrows(DatabaseException.class, () -> db.queryAccount(100));
        assertThrows(DatabaseException.class, () -> db.updateAccount(a));
        assertThrows(DatabaseException.class, () -> db.queryAccountsByCustomer(1));
        assertThrows(DatabaseException.class, () -> db.queryAllAccounts());
        assertThrows(DatabaseException.class, () -> db.deleteAccount(100));
    }

    // ---------- customers ----------

    @Test
    void testInsertAndQueryCustomer() throws Exception {
        Customer c = new Customer(1, "John", "john@mail.com", "111-111-1111");
        db.insertCustomer(c);
        assertEquals(c, db.queryCustomer(1));
    }

    @Test
    void testQueryCustomerNotFound() throws Exception {
        assertNull(db.queryCustomer(999));
    }

    @Test
    void testInsertDuplicateCustomer() throws Exception {
        db.insertCustomer(new Customer(1, "John", "a@b.c", "1"));
        assertThrows(DatabaseException.class, () -> db.insertCustomer(new Customer(1, "Jane", "d@e.f", "2")));
    }

    @Test
    void testInsertCustomerChangingNoRows() throws Exception {
        DBConnection d = dbUpdatingNoRows();
        assertThrows(DatabaseException.class, () -> d.insertCustomer(new Customer(1, "John", "a@b.c", "1")));
    }

    @Test
    void testQueryAllCustomers() throws Exception {
        assertTrue(db.queryAllCustomers().isEmpty());
        db.insertCustomer(new Customer(1, "John", "a@b.c", "1"));
        db.insertCustomer(new Customer(2, "Jane", "d@e.f", "2"));
        assertEquals(2, db.queryAllCustomers().size());
    }

    @Test
    void testDeleteCustomer() throws Exception {
        db.insertCustomer(new Customer(1, "John", "a@b.c", "1"));
        assertTrue(db.deleteCustomer(1));
        assertNull(db.queryCustomer(1));
        assertFalse(db.deleteCustomer(1));
    }

    @Test
    void testCustomerMethodsWrapSqlFailures() throws Exception {
        jdbc.close();
        assertThrows(DatabaseException.class, () -> db.insertCustomer(new Customer(1, "John", "a@b.c", "1")));
        assertThrows(DatabaseException.class, () -> db.queryCustomer(1));
        assertThrows(DatabaseException.class, () -> db.queryAllCustomers());
        assertThrows(DatabaseException.class, () -> db.deleteCustomer(1));
    }

    // ---------- transactions ----------

    @Test
    void testInsertAndQueryEveryTransactionType() throws Exception {
        Transaction deposit = new Transaction(1, 100, TransactionType.DEPOSIT, bd("50.00"), null, TS);
        Transaction withdrawal = new Transaction(2, 100, TransactionType.WITHDRAWAL, bd("20.00"), null, TS);
        Transaction transfer = new Transaction(3, 100, TransactionType.TRANSFER, bd("-10.00"), "ref-1", TS);
        db.insertTransaction(deposit);
        db.insertTransaction(withdrawal);
        db.insertTransaction(transfer);

        assertEquals(deposit, db.queryTransaction(1));
        assertEquals(withdrawal, db.queryTransaction(2));
        assertEquals(transfer, db.queryTransaction(3));
    }

    @Test
    void testQueryTransactionNotFound() throws Exception {
        assertNull(db.queryTransaction(999));
    }

    @Test
    void testInsertDuplicateTransaction() throws Exception {
        db.insertTransaction(new Transaction(1, 100, TransactionType.DEPOSIT, bd("50.00"), null, TS));
        assertThrows(DatabaseException.class,
                () -> db.insertTransaction(new Transaction(1, 100, TransactionType.DEPOSIT, bd("5.00"), null, TS)));
    }

    @Test
    void testInsertTransactionChangingNoRows() throws Exception {
        DBConnection d = dbUpdatingNoRows();
        assertThrows(DatabaseException.class,
                () -> d.insertTransaction(new Transaction(1, 100, TransactionType.DEPOSIT, bd("50.00"), null, TS)));
    }

    @Test
    void testQueryTransactionsByAccount() throws Exception {
        db.insertTransaction(new Transaction(1, 100, TransactionType.DEPOSIT, bd("50.00"), null, TS));
        db.insertTransaction(new Transaction(2, 100, TransactionType.WITHDRAWAL, bd("20.00"), null, TS));
        db.insertTransaction(new Transaction(3, 200, TransactionType.DEPOSIT, bd("5.00"), null, TS));

        List<Transaction> result = db.queryTransactionsByAccount(100);
        assertEquals(2, result.size());
        assertTrue(db.queryTransactionsByAccount(300).isEmpty());
    }

    @Test
    void testQueryAllTransactions() throws Exception {
        assertTrue(db.queryAllTransactions().isEmpty());
        db.insertTransaction(new Transaction(1, 100, TransactionType.DEPOSIT, bd("50.00"), null, TS));
        db.insertTransaction(new Transaction(2, 200, TransactionType.DEPOSIT, bd("5.00"), null, TS));
        assertEquals(2, db.queryAllTransactions().size());
    }

    @Test
    void testDeleteTransaction() throws Exception {
        db.insertTransaction(new Transaction(1, 100, TransactionType.DEPOSIT, bd("50.00"), null, TS));
        assertTrue(db.deleteTransaction(1));
        assertNull(db.queryTransaction(1));
        assertFalse(db.deleteTransaction(1));
    }

    @Test
    void testUnknownTransactionTypeInDatabase() throws Exception {
        rawUpdate("INSERT INTO transactions VALUES (1, 100, 'BOGUS', 5, NULL, '2026-01-02 03:04:05')");
        assertThrows(DatabaseException.class, () -> db.queryTransaction(1));
        assertThrows(DatabaseException.class, () -> db.queryTransactionsByAccount(100));
        assertThrows(DatabaseException.class, () -> db.queryAllTransactions());
    }

    @Test
    void testTransactionMethodsWrapSqlFailures() throws Exception {
        jdbc.close();
        Transaction t = new Transaction(1, 100, TransactionType.DEPOSIT, bd("50.00"), null, TS);
        assertThrows(DatabaseException.class, () -> db.insertTransaction(t));
        assertThrows(DatabaseException.class, () -> db.queryTransaction(1));
        assertThrows(DatabaseException.class, () -> db.queryTransactionsByAccount(100));
        assertThrows(DatabaseException.class, () -> db.queryAllTransactions());
        assertThrows(DatabaseException.class, () -> db.deleteTransaction(1));
    }
}

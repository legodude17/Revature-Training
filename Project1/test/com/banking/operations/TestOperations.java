package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.exception.InvalidCustomerException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

public class TestOperations {
    @Mock
    private DBConnection conn;
    @Mock
    private Scanner sc;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateCustomer() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        when(sc.nextLine()).thenReturn("John", "john@mail.com", "111-111-1111");
        BankOperations.CREATE_CUSTOMER.getInput(sc);
        verify(sc, times(3)).nextLine();
        BankOperations.CREATE_CUSTOMER.execute(conn);

        // The operation generates a random id, so capture the customer instead of matching by equals
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(conn).insertCustomer(captor.capture());
        Customer c = captor.getValue();
        assertEquals("John", c.name);
        assertEquals("john@mail.com", c.email);
        assertEquals("111-111-1111", c.phone);
    }

    // ---------- CREATE_ACCOUNT ----------

    @Test
    void testCreateCurrentAccount() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        when(sc.nextInt()).thenReturn(42);
        when(sc.nextBoolean()).thenReturn(true);
        BankOperations.CREATE_ACCOUNT.getInput(sc);
        verify(sc).nextInt();
        verify(sc).nextBoolean();
        BankOperations.CREATE_ACCOUNT.execute(conn);

        // The operation generates a random account number, so capture the account
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(conn).insertAccount(captor.capture());
        Account a = captor.getValue();
        assertTrue(a instanceof CurrentAccount);
        assertEquals(42, a.customer_id);
        assertEquals(0, a.balance);
        assertEquals(Date.valueOf(LocalDate.now()), a.created_date);
    }

    @Test
    void testCreateSavingsAccount() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        when(sc.nextInt()).thenReturn(7);
        when(sc.nextBoolean()).thenReturn(false);
        BankOperations.CREATE_ACCOUNT.getInput(sc);
        BankOperations.CREATE_ACCOUNT.execute(conn);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(conn).insertAccount(captor.capture());
        Account a = captor.getValue();
        assertTrue(a instanceof SavingsAccount);
        assertEquals(7, a.customer_id);
        assertEquals(0, a.balance);
    }

    // ---------- VIEW_CUSTOMER_DETAILS ----------

    @Test
    void testViewCustomerDetails() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        when(sc.nextInt()).thenReturn(5);
        when(conn.queryCustomer(5)).thenReturn(new Customer(5, "John", "john@mail.com", "111-111-1111"));
        BankOperations.VIEW_CUSTOMER_DETAILS.getInput(sc);
        verify(sc).nextInt();
        BankOperations.VIEW_CUSTOMER_DETAILS.execute(conn);

        verify(conn).queryCustomer(5);
    }

    @Test
    void testViewCustomerDetailsNotExisting() throws InvalidAccountException, InsufficientBalanceException, DatabaseException {
        when(sc.nextInt()).thenReturn(5);
        when(conn.queryCustomer(5)).thenReturn(null);
        BankOperations.VIEW_CUSTOMER_DETAILS.getInput(sc);
        verify(sc).nextInt();
        assertThrows(InvalidAccountException.class, () -> BankOperations.VIEW_CUSTOMER_DETAILS.execute(conn));
        verify(conn).queryCustomer(5);
    }

    // ---------- DEPOSIT ----------

    @Test
    void testDeposit() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, 100, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(123L);
        when(sc.nextDouble()).thenReturn(50.0);
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.DEPOSIT.getInput(sc);
        verify(sc).nextLong();
        verify(sc).nextDouble();
        BankOperations.DEPOSIT.execute(conn);

        assertEquals(150, account.balance);
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(conn).insertTransaction(captor.capture());
        Transaction t = captor.getValue();
        assertEquals(123, t.account_number);
        assertEquals(TransactionType.DEPOSIT, t.type);
        assertEquals(50, t.amount);
        assertNull(t.reference);
    }

    @Test
    void testDepositNonPositiveAmount() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, 100, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(123L);
        when(sc.nextDouble()).thenReturn(-5.0);
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.DEPOSIT.getInput(sc);
        BankOperations.DEPOSIT.execute(conn);

        assertEquals(100, account.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testDepositInvalidAccount() throws DatabaseException {
        when(sc.nextLong()).thenReturn(999L);
        when(sc.nextDouble()).thenReturn(50.0);
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.DEPOSIT.getInput(sc);

        assertThrows(InvalidAccountException.class, () -> BankOperations.DEPOSIT.execute(conn));
        verify(conn, never()).insertTransaction(any());
    }

    // ---------- WITHDRAW ----------

    @Test
    void testWithdraw() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, 100, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(123L);
        when(sc.nextDouble()).thenReturn(40.0);
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.WITHDRAW.getInput(sc);
        verify(sc).nextLong();
        verify(sc).nextDouble();
        BankOperations.WITHDRAW.execute(conn);

        assertEquals(60, account.balance);
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(conn).insertTransaction(captor.capture());
        Transaction t = captor.getValue();
        assertEquals(123, t.account_number);
        assertEquals(TransactionType.WITHDRAWAL, t.type);
        assertEquals(40, t.amount);
    }

    @Test
    void testWithdrawInsufficientFunds() throws DatabaseException {
        Account account = new CurrentAccount(123, 1, 10, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(123L);
        when(sc.nextDouble()).thenReturn(40.0);
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.WITHDRAW.getInput(sc);

        assertThrows(InsufficientBalanceException.class, () -> BankOperations.WITHDRAW.execute(conn));
        assertEquals(10, account.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testWithdrawInvalidAccount() throws DatabaseException {
        when(sc.nextLong()).thenReturn(999L);
        when(sc.nextDouble()).thenReturn(40.0);
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.WITHDRAW.getInput(sc);

        assertThrows(InvalidAccountException.class, () -> BankOperations.WITHDRAW.execute(conn));
    }

    // ---------- CHECK_BALANCE ----------

    @Test
    void testCheckBalance() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new SavingsAccount(123, 1, 100, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(123L);
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.CHECK_BALANCE.getInput(sc);
        verify(sc).nextLong();
        BankOperations.CHECK_BALANCE.execute(conn);

        verify(conn).queryAccount(123);
        assertEquals(100, account.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testCheckBalanceInvalidAccount() throws DatabaseException {
        when(sc.nextLong()).thenReturn(999L);
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.CHECK_BALANCE.getInput(sc);

        assertThrows(InvalidAccountException.class, () -> BankOperations.CHECK_BALANCE.execute(conn));
    }

    // ---------- TRANSFER ----------

    @Test
    void testTransfer() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account from = new CurrentAccount(1, 1, 100, Date.valueOf(LocalDate.now()));
        Account to = new SavingsAccount(2, 2, 20, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(1L, 2L);
        when(sc.nextDouble()).thenReturn(30.0);
        when(conn.queryAccount(1)).thenReturn(from);
        when(conn.queryAccount(2)).thenReturn(to);
        BankOperations.TRANSFER.getInput(sc);
        verify(sc, times(2)).nextLong();
        verify(sc).nextDouble();
        BankOperations.TRANSFER.execute(conn);

        assertEquals(70, from.balance);
        assertEquals(50, to.balance);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(conn, times(2)).insertTransaction(captor.capture());
        List<Transaction> ts = captor.getAllValues();
        Transaction out = ts.get(0);
        Transaction in = ts.get(1);
        assertEquals(1, out.account_number);
        assertEquals(-30, out.amount);
        assertEquals(TransactionType.TRANSFER, out.type);
        assertEquals(2, in.account_number);
        assertEquals(30, in.amount);
        assertEquals(TransactionType.TRANSFER, in.type);
        // Both sides of the transfer share a reference
        assertNotNull(out.reference);
        assertEquals(out.reference, in.reference);
    }

    @Test
    void testTransferInvalidSender() throws DatabaseException {
        when(sc.nextLong()).thenReturn(1L, 2L);
        when(sc.nextDouble()).thenReturn(30.0);
        when(conn.queryAccount(1)).thenReturn(null);
        when(conn.queryAccount(2)).thenReturn(new SavingsAccount(2, 2, 20, Date.valueOf(LocalDate.now())));
        BankOperations.TRANSFER.getInput(sc);

        assertThrows(InvalidAccountException.class, () -> BankOperations.TRANSFER.execute(conn));
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testTransferInvalidReceiver() throws DatabaseException {
        Account from = new CurrentAccount(1, 1, 100, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(1L, 2L);
        when(sc.nextDouble()).thenReturn(30.0);
        when(conn.queryAccount(1)).thenReturn(from);
        when(conn.queryAccount(2)).thenReturn(null);
        BankOperations.TRANSFER.getInput(sc);

        assertThrows(InvalidAccountException.class, () -> BankOperations.TRANSFER.execute(conn));
        assertEquals(100, from.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testTransferSameAccount() throws DatabaseException {
        Account acc = new CurrentAccount(1, 1, 100, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(1L, 1L);
        when(sc.nextDouble()).thenReturn(30.0);
        when(conn.queryAccount(1)).thenReturn(acc);
        BankOperations.TRANSFER.getInput(sc);

        assertThrows(InvalidAccountException.class, () -> BankOperations.TRANSFER.execute(conn));
        assertEquals(100, acc.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testTransferInsufficientFunds() throws DatabaseException {
        Account from = new CurrentAccount(1, 1, 10, Date.valueOf(LocalDate.now()));
        Account to = new SavingsAccount(2, 2, 20, Date.valueOf(LocalDate.now()));
        when(sc.nextLong()).thenReturn(1L, 2L);
        when(sc.nextDouble()).thenReturn(30.0);
        when(conn.queryAccount(1)).thenReturn(from);
        when(conn.queryAccount(2)).thenReturn(to);
        BankOperations.TRANSFER.getInput(sc);

        assertThrows(InsufficientBalanceException.class, () -> BankOperations.TRANSFER.execute(conn));
        assertEquals(10, from.balance);
        assertEquals(20, to.balance);
        verify(conn, never()).insertTransaction(any());
    }

    // ---------- VIEW_TRANSACTION_HISTORY ----------

    @Test
    void testViewTransactionHistory() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, 100, Date.valueOf(LocalDate.now()));
        List<Transaction> history = List.of(
                new Transaction(1, 123, TransactionType.DEPOSIT, 50, null, Timestamp.from(Instant.now())),
                new Transaction(2, 123, TransactionType.TRANSFER, -10, "ref-1", Timestamp.from(Instant.now())));
        when(sc.nextLong()).thenReturn(123L);
        when(conn.queryAccount(123)).thenReturn(account);
        when(conn.queryTransactionsByAccount(123)).thenReturn(history);
        BankOperations.VIEW_TRANSACTION_HISTORY.getInput(sc);
        verify(sc).nextLong();
        BankOperations.VIEW_TRANSACTION_HISTORY.execute(conn);

        verify(conn).queryTransactionsByAccount(123);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testViewTransactionHistoryInvalidAccount() throws DatabaseException {
        when(sc.nextLong()).thenReturn(999L);
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.VIEW_TRANSACTION_HISTORY.getInput(sc);

        assertThrows(InvalidAccountException.class, () -> BankOperations.VIEW_TRANSACTION_HISTORY.execute(conn));
        verify(conn, never()).queryTransactionsByAccount(999);
    }
}

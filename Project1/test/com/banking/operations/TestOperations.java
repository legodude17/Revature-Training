package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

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
import com.banking.utility.InputUtility;

public class TestOperations {
    @Mock
    private DBConnection conn;
    @Mock
    private InputUtility input;

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    /** BigDecimal.equals is scale-sensitive, so compare numeric value only. */
    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, bd(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateCustomer() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        when(input.nextLine(anyString())).thenReturn("John", "john@mail.com", "111-111-1111");
        BankOperations.CREATE_CUSTOMER.getInput(input);
        verify(input, times(3)).nextLine(anyString());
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
        when(input.nextInt(anyString())).thenReturn(42);
        when(conn.queryCustomer(42)).thenReturn(new Customer(42, "John", "john@mail.com", "111-111-1111"));
        when(input.nextBoolean(anyString())).thenReturn(true);
        BankOperations.CREATE_ACCOUNT.getInput(input);
        verify(input).nextInt(anyString());
        verify(input).nextBoolean(anyString());
        BankOperations.CREATE_ACCOUNT.execute(conn);

        // The operation generates a random account number, so capture the account
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(conn).insertAccount(captor.capture());
        Account a = captor.getValue();
        assertTrue(a instanceof CurrentAccount);
        assertEquals(42, a.customer_id);
        assertAmount("0", a.balance);
        assertEquals(Date.valueOf(LocalDate.now()), a.created_date);
    }

    @Test
    void testCreateSavingsAccount() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        when(input.nextInt(anyString())).thenReturn(7);
        when(conn.queryCustomer(7)).thenReturn(new Customer(7, "Jane", "jane@mail.com", "222-222-2222"));
        when(input.nextBoolean(anyString())).thenReturn(false);
        BankOperations.CREATE_ACCOUNT.getInput(input);
        BankOperations.CREATE_ACCOUNT.execute(conn);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(conn).insertAccount(captor.capture());
        Account a = captor.getValue();
        assertTrue(a instanceof SavingsAccount);
        assertEquals(7, a.customer_id);
        assertAmount("0", a.balance);
    }

    @Test
    void testCreateAccountCustomerNotExisting() throws DatabaseException {
        when(input.nextInt(anyString())).thenReturn(42);
        when(input.nextBoolean(anyString())).thenReturn(true);
        when(conn.queryCustomer(42)).thenReturn(null);
        BankOperations.CREATE_ACCOUNT.getInput(input);

        assertThrows(InvalidCustomerException.class, () -> BankOperations.CREATE_ACCOUNT.execute(conn));
        verify(conn, never()).insertAccount(any());
    }

    // ---------- VIEW_CUSTOMER_DETAILS ----------

    @Test
    void testViewCustomerDetails() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        when(input.nextInt(anyString())).thenReturn(5);
        when(conn.queryCustomer(5)).thenReturn(new Customer(5, "John", "john@mail.com", "111-111-1111"));
        BankOperations.VIEW_CUSTOMER_DETAILS.getInput(input);
        verify(input).nextInt(anyString());
        BankOperations.VIEW_CUSTOMER_DETAILS.execute(conn);

        verify(conn).queryCustomer(5);
    }

    @Test
    void testViewCustomerDetailsNotExisting() throws InvalidAccountException, InsufficientBalanceException, DatabaseException {
        when(input.nextInt(anyString())).thenReturn(5);
        when(conn.queryCustomer(5)).thenReturn(null);
        BankOperations.VIEW_CUSTOMER_DETAILS.getInput(input);
        verify(input).nextInt(anyString());
        assertThrows(InvalidCustomerException.class, () -> BankOperations.VIEW_CUSTOMER_DETAILS.execute(conn));
        verify(conn).queryCustomer(5);
    }

    // ---------- DEPOSIT ----------

    @Test
    void testDeposit() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, bd("100"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("50.0"));
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.DEPOSIT.getInput(input);
        verify(input).nextLong(anyString());
        verify(input).nextBigDecimal(anyString());
        BankOperations.DEPOSIT.execute(conn);

        assertAmount("150", account.balance);
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(conn).insertTransaction(captor.capture());
        Transaction t = captor.getValue();
        assertEquals(123, t.account_number);
        assertEquals(TransactionType.DEPOSIT, t.type);
        assertAmount("50", t.amount);
        assertNull(t.reference);
    }

    @Test
    void testDepositNonPositiveAmount() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, bd("100"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("-5.0"));
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.DEPOSIT.getInput(input);
        assertThrows(InvalidAmountException.class, () -> BankOperations.DEPOSIT.execute(conn));

        assertAmount("100", account.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testDepositInvalidAccount() throws DatabaseException {
        when(input.nextLong(anyString())).thenReturn(999L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("50.0"));
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.DEPOSIT.getInput(input);

        assertThrows(InvalidAccountException.class, () -> BankOperations.DEPOSIT.execute(conn));
        verify(conn, never()).insertTransaction(any());
    }

    // ---------- WITHDRAW ----------

    @Test
    void testWithdraw() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, bd("100"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("40.0"));
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.WITHDRAW.getInput(input);
        verify(input).nextLong(anyString());
        verify(input).nextBigDecimal(anyString());
        BankOperations.WITHDRAW.execute(conn);

        assertAmount("60", account.balance);
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(conn).insertTransaction(captor.capture());
        Transaction t = captor.getValue();
        assertEquals(123, t.account_number);
        assertEquals(TransactionType.WITHDRAWAL, t.type);
        assertAmount("40", t.amount);
    }

    @Test
    void testWithdrawInsufficientFunds() throws DatabaseException {
        Account account = new CurrentAccount(123, 1, bd("10"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("40.0"));
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.WITHDRAW.getInput(input);

        assertThrows(InsufficientBalanceException.class, () -> BankOperations.WITHDRAW.execute(conn));
        assertAmount("10", account.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testWithdrawInvalidAccount() throws DatabaseException {
        when(input.nextLong(anyString())).thenReturn(999L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("40.0"));
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.WITHDRAW.getInput(input);

        assertThrows(InvalidAccountException.class, () -> BankOperations.WITHDRAW.execute(conn));
    }

    @Test
    void testWithdrawNonPositiveAmount() throws DatabaseException {
        Account account = new CurrentAccount(123, 1, bd("100"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(conn.queryAccount(123)).thenReturn(account);

        // Zero and negative amounts must both be rejected
        for (BigDecimal amount : new BigDecimal[] { bd("0.0"), bd("-5.0") }) {
            when(input.nextBigDecimal(anyString())).thenReturn(amount);
            BankOperations.WITHDRAW.getInput(input);
            assertThrows(InvalidAmountException.class, () -> BankOperations.WITHDRAW.execute(conn));
        }

        assertAmount("100", account.balance);
        verify(conn, never()).updateAccount(any());
        verify(conn, never()).insertTransaction(any());
    }

    // ---------- CHECK_BALANCE ----------

    @Test
    void testCheckBalance() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new SavingsAccount(123, 1, bd("100"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(conn.queryAccount(123)).thenReturn(account);
        BankOperations.CHECK_BALANCE.getInput(input);
        verify(input).nextLong(anyString());
        BankOperations.CHECK_BALANCE.execute(conn);

        verify(conn).queryAccount(123);
        assertAmount("100", account.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testCheckBalanceInvalidAccount() throws DatabaseException {
        when(input.nextLong(anyString())).thenReturn(999L);
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.CHECK_BALANCE.getInput(input);

        assertThrows(InvalidAccountException.class, () -> BankOperations.CHECK_BALANCE.execute(conn));
    }

    // ---------- TRANSFER ----------

    @Test
    void testTransfer() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account from = new CurrentAccount(1, 1, bd("100"), Date.valueOf(LocalDate.now()));
        Account to = new SavingsAccount(2, 2, bd("20"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(1L, 2L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("30.0"));
        when(conn.queryAccount(1)).thenReturn(from);
        when(conn.queryAccount(2)).thenReturn(to);
        BankOperations.TRANSFER.getInput(input);
        verify(input, times(2)).nextLong(anyString());
        verify(input).nextBigDecimal(anyString());
        BankOperations.TRANSFER.execute(conn);

        assertAmount("70", from.balance);
        assertAmount("50", to.balance);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(conn, times(2)).insertTransaction(captor.capture());
        List<Transaction> ts = captor.getAllValues();
        Transaction out = ts.get(0);
        Transaction in = ts.get(1);
        assertEquals(1, out.account_number);
        assertAmount("-30", out.amount);
        assertEquals(TransactionType.TRANSFER, out.type);
        assertEquals(2, in.account_number);
        assertAmount("30", in.amount);
        assertEquals(TransactionType.TRANSFER, in.type);
        // Both sides of the transfer share a reference
        assertNotNull(out.reference);
        assertEquals(out.reference, in.reference);
    }

    @Test
    void testTransferInvalidSender() throws DatabaseException {
        when(input.nextLong(anyString())).thenReturn(1L, 2L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("30.0"));
        when(conn.queryAccount(1)).thenReturn(null);
        when(conn.queryAccount(2)).thenReturn(new SavingsAccount(2, 2, bd("20"), Date.valueOf(LocalDate.now())));
        BankOperations.TRANSFER.getInput(input);

        assertThrows(InvalidAccountException.class, () -> BankOperations.TRANSFER.execute(conn));
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testTransferInvalidReceiver() throws DatabaseException {
        Account from = new CurrentAccount(1, 1, bd("100"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(1L, 2L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("30.0"));
        when(conn.queryAccount(1)).thenReturn(from);
        when(conn.queryAccount(2)).thenReturn(null);
        BankOperations.TRANSFER.getInput(input);

        assertThrows(InvalidAccountException.class, () -> BankOperations.TRANSFER.execute(conn));
        assertAmount("100", from.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testTransferSameAccount() throws DatabaseException {
        Account acc = new CurrentAccount(1, 1, bd("100"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(1L, 1L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("30.0"));
        when(conn.queryAccount(1)).thenReturn(acc);
        BankOperations.TRANSFER.getInput(input);

        assertThrows(InvalidAccountException.class, () -> BankOperations.TRANSFER.execute(conn));
        assertAmount("100", acc.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testTransferInsufficientFunds() throws DatabaseException {
        Account from = new CurrentAccount(1, 1, bd("10"), Date.valueOf(LocalDate.now()));
        Account to = new SavingsAccount(2, 2, bd("20"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(1L, 2L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("30.0"));
        when(conn.queryAccount(1)).thenReturn(from);
        when(conn.queryAccount(2)).thenReturn(to);
        BankOperations.TRANSFER.getInput(input);

        assertThrows(InsufficientBalanceException.class, () -> BankOperations.TRANSFER.execute(conn));
        assertAmount("10", from.balance);
        assertAmount("20", to.balance);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testTransferNonPositiveAmount() throws DatabaseException {
        Account from = new CurrentAccount(1, 1, bd("100"), Date.valueOf(LocalDate.now()));
        Account to = new SavingsAccount(2, 2, bd("20"), Date.valueOf(LocalDate.now()));
        when(input.nextLong(anyString())).thenReturn(1L, 2L, 1L, 2L);
        when(input.nextBigDecimal(anyString())).thenReturn(bd("0.0"), bd("-30.0"));
        when(conn.queryAccount(1)).thenReturn(from);
        when(conn.queryAccount(2)).thenReturn(to);

        // Zero and negative amounts must both be rejected
        for (int i = 0; i < 2; i++) {
            BankOperations.TRANSFER.getInput(input);
            assertThrows(InvalidAmountException.class, () -> BankOperations.TRANSFER.execute(conn));
        }

        assertAmount("100", from.balance);
        assertAmount("20", to.balance);
        verify(conn, never()).updateAccount(any());
        verify(conn, never()).insertTransaction(any());
    }

    // ---------- VIEW_TRANSACTION_HISTORY ----------

    @Test
    void testViewTransactionHistory() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, bd("100"), Date.valueOf(LocalDate.now()));
        List<Transaction> history = List.of(
                new Transaction(1, 123, TransactionType.DEPOSIT, bd("50.00"), null, Timestamp.from(Instant.now())),
                new Transaction(2, 123, TransactionType.TRANSFER, bd("-10.00"), "ref-1", Timestamp.from(Instant.now())));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(conn.queryAccount(123)).thenReturn(account);
        when(conn.queryTransactionsByAccount(123)).thenReturn(history);
        BankOperations.VIEW_TRANSACTION_HISTORY.getInput(input);
        verify(input).nextLong(anyString());
        BankOperations.VIEW_TRANSACTION_HISTORY.execute(conn);

        verify(conn).queryTransactionsByAccount(123);
        verify(conn, never()).insertTransaction(any());
    }

    @Test
    void testViewTransactionHistoryInvalidAccount() throws DatabaseException {
        when(input.nextLong(anyString())).thenReturn(999L);
        when(conn.queryAccount(999)).thenReturn(null);
        BankOperations.VIEW_TRANSACTION_HISTORY.getInput(input);

        assertThrows(InvalidAccountException.class, () -> BankOperations.VIEW_TRANSACTION_HISTORY.execute(conn));
        verify(conn, never()).queryTransactionsByAccount(999);
    }

    @Test
    void testViewTransactionHistoryWithWithdrawal() throws InvalidAccountException, InsufficientBalanceException, InvalidCustomerException, DatabaseException, InvalidAmountException {
        Account account = new CurrentAccount(123, 1, bd("100"), Date.valueOf(LocalDate.now()));
        Timestamp now = Timestamp.from(Instant.now());
        List<Transaction> history = List.of(
                new Transaction(1, 123, TransactionType.DEPOSIT, bd("50.00"), null, now),
                new Transaction(2, 123, TransactionType.WITHDRAWAL, bd("20.00"), null, now),
                new Transaction(3, 123, TransactionType.TRANSFER, bd("10.00"), "ref-1", now),
                new Transaction(4, 123, TransactionType.TRANSFER, bd("-5.00"), "ref-2", now));
        when(input.nextLong(anyString())).thenReturn(123L);
        when(conn.queryAccount(123)).thenReturn(account);
        when(conn.queryTransactionsByAccount(123)).thenReturn(history);
        BankOperations.VIEW_TRANSACTION_HISTORY.getInput(input);

        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            BankOperations.VIEW_TRANSACTION_HISTORY.execute(conn);
        } finally {
            System.setOut(originalOut);
        }

        // In = 50 deposit + 10 incoming transfer; Out = 20 withdrawal + 5 outgoing transfer
        assertTrue(captured.toString().contains("Total In: 60.00 | Total Out: 25.00 | Net Change: 35.00"),
                captured.toString());
    }
}

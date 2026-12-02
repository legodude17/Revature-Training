package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Customer;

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
    void testCreateCustomer() throws InvalidAccountException, InsufficientBalanceException {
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
}

package com.banking.operations;

import java.util.Scanner;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InvalidCustomerException;
import com.banking.model.Customer;
import com.banking.utility.InputUtility;

public class ViewCustomerDetailsOperation extends BankOperation {
    private int customerId;
    @Override
    public void getInput(InputUtility input) {
        customerId = input.nextInt("Customer ID");
    }

    @Override
    public void execute(DBConnection conn) throws InvalidCustomerException, DatabaseException {
        System.out.println("Customer ID: " + customerId);
        Customer customer = conn.queryCustomer(customerId);
        if (customer == null) {
            throw new InvalidCustomerException();
        }
        System.out.println("Name: " + customer.name);
        System.out.println("Email: " + customer.email);
        System.out.println("Phone: " + customer.phone);
    }
}

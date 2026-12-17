package com.banking.operations;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
import com.banking.exception.InvalidCustomerException;
import com.banking.model.Customer;
import com.banking.utility.AccountNumberGenerator;
import com.banking.utility.InputUtility;

public class CreateCustomerOperation extends BankOperation {
    private String name;
    private String email;
    private String phone;

    @Override
    public void getInput(InputUtility input) {
        name = input.nextLine("Enter the customer name");
        email = input.nextLine("Enter the customer email");
        phone = input.nextLine("Enter the customer phone: ");
    }

    @Override
    public void execute(DBConnection conn) throws DatabaseException, InvalidCustomerException {
        if (conn.queryCustomerByEmail(email) != null) {
            throw new InvalidCustomerException("Email already in use.");
        }
        if (name.trim().length() <= 0) {
        	throw new InvalidCustomerException("Name cannot be blank.");
        }
        if (email.contains(" ")) {
            throw new InvalidCustomerException("Email cannot contain spaces");
        }
        if (!email.contains("@")) {
            throw new InvalidCustomerException("Email must contain an @.");
        }
        if (phone.length() > 15) {
            throw new InvalidCustomerException("Phone number must not be longer than 15 characters");
        }

        Customer newCustomer = new Customer(
                (int) AccountNumberGenerator.generateAccountNumber(),
                name,
                email,
                phone);
        name = null;
        email = null;
        phone = null;
        
        conn.insertCustomer(newCustomer);

        System.out.println("Customer " + newCustomer.id + " created!");
    }
}

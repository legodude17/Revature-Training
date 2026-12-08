package com.banking.operations;

import com.banking.database.DBConnection;
import com.banking.exception.DatabaseException;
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
    public void execute(DBConnection conn) throws DatabaseException {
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

package com.banking.model;

import java.time.LocalDate;

public abstract class Account {
    public long account_number;
    public int customer_id;
    public double balance;
    public LocalDate created_date;

    public Account(long account_number, int customer_id, double balance, LocalDate created_date) {
        this.account_number = account_number;
        this.customer_id = customer_id;
        this.balance = balance;
        this.created_date = created_date;
    }

    public abstract String getType();

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (int) (account_number ^ (account_number >>> 32));
        result = prime * result + customer_id;
        long temp;
        temp = Double.doubleToLongBits(balance);
        result = prime * result + (int) (temp ^ (temp >>> 32));
        result = prime * result + ((created_date == null) ? 0 : created_date.hashCode());
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Account other = (Account) obj;
        if (account_number != other.account_number)
            return false;
        if (customer_id != other.customer_id)
            return false;
        if (Double.doubleToLongBits(balance) != Double.doubleToLongBits(other.balance))
            return false;
        if (created_date == null) {
            if (other.created_date != null)
                return false;
        } else if (!created_date.equals(other.created_date))
            return false;
        if (getType() == null) {
            if (other.getType() != null)
                return false;
        } else if (!getType().equals(other.getType()))
            return false;
        return true;
    }

    
}

package com.banking.model;

import java.time.LocalDate;

public class Transaction {
    public int id;
    public long account_number;
    public TransactionType type;
    public double amount;
    public String reference;
    public LocalDate date;

    public Transaction(int id, long account_number, TransactionType type, double amount, String reference, LocalDate date) {
        this.id = id;
        this.account_number = account_number;
        this.type = type;
        this.amount = amount;
        this.reference = reference;
        this.date = date;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        result = prime * result + (int) (account_number ^ (account_number >>> 32));
        result = prime * result + ((type == null) ? 0 : type.hashCode());
        long temp;
        temp = Double.doubleToLongBits(amount);
        result = prime * result + (int) (temp ^ (temp >>> 32));
        result = prime * result + ((reference == null) ? 0 : reference.hashCode());
        result = prime * result + ((date == null) ? 0 : date.hashCode());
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
        Transaction other = (Transaction) obj;
        if (id != other.id)
            return false;
        if (account_number != other.account_number)
            return false;
        if (type != other.type)
            return false;
        if (Double.doubleToLongBits(amount) != Double.doubleToLongBits(other.amount))
            return false;
        if (reference == null) {
            if (other.reference != null)
                return false;
        } else if (!reference.equals(other.reference))
            return false;
        if (date == null) {
            if (other.date != null)
                return false;
        } else if (!date.equals(other.date))
            return false;
        return true;
    }

    
}

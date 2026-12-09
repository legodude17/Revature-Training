"use strict";

class Account {
    static bankName = "CitiBank";
    static numOfAccounts = 0;

    #balance;

    constructor(owner, balance = 0) {
        this.owner = owner;
        this.#balance = balance;
        Account.numOfAccounts++;
    }

    get balance() {
        return this.#balance;
    }

    deposit(amount) {
        if (amount <= 0) {
            console.log("Invalid deposit amount");
        } else {
            console.log("Amount deposited successfully");
            this.#balance += amount;
        }
    }

    withdraw(amount) {
        if (amount <= 0) {
            console.log("Invalid withdraw amount");
        } else if (amount > this.#balance) {
            console.log("Insufficient balance");
        } else {
            console.log("Withdrawal successful");
            this.#balance -= amount;
        }
    }

    displayDetails() {
        console.log(`Bank Name: ${Account.bankName} | Account Num: ${Account.numOfAccounts} | Balance: \$${this.#balance}`);
    }
}

class SavingsAccount extends Account {
    #rate;

    constructor(owner, balance = 0, rate = 0) {
        super(owner, balance);
        this.#rate = rate;
    }

    addInterest() {
        let interest = this.balance * this.#rate;
        this.deposit(interest);
    }

    displayDetails() {
        super.displayDetails();
        console.log("Interest Rate:", this.#rate);
    }
}

let savingsAccount = new SavingsAccount("jamie", 100, 0.1);
savingsAccount.displayDetails();
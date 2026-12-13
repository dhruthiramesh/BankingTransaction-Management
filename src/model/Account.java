
package model;

public abstract class Account {

    protected String accountNumber;
    protected String holderName;
    protected double balance;

    public Account(String accountNumber, String holderName, double balance) {

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid account number.");
        }

        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name cannot be empty.");
        }

        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("Invalid initial balance.");
        }

        this.accountNumber = accountNumber;
        this.holderName = holderName.trim();
        this.balance = balance;
    }

    // Deposit money
    public void deposit(double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Invalid deposit amount.");
        }

        if (!Double.isFinite(balance + amount)) {
            throw new IllegalArgumentException("Balance limit exceeded.");
        }

        balance += amount;
    }

    // Withdraw money - implemented by subclasses
    public abstract boolean withdraw(double amount);

    // Get account type
    public abstract String getAccountType();

    // Getter methods
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    // Display account details
    public void displayAccountDetails() {

        System.out.println("\n--------------------------------");
        System.out.println("Account Number : " + accountNumber);
        System.out.println("Holder Name    : " + holderName);
        System.out.println("Account Type   : " + getAccountType());
        System.out.printf("Balance        : Rs. %.2f%n", balance);
        System.out.println("--------------------------------");
    }
}

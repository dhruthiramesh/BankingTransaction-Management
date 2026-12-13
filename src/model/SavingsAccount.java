package model;

public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 1000.0;

    public SavingsAccount(String accountNumber, String holderName, double balance) {

        super(accountNumber, holderName, balance);

        if (balance < MINIMUM_BALANCE) {
            throw new IllegalArgumentException(
                "Savings account requires a minimum opening balance of Rs. 1000."
            );
        }
    }

    @Override
    public boolean withdraw(double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Invalid withdrawal amount.");
            return false;
        }

        if (balance - amount >= MINIMUM_BALANCE) {
            balance -= amount;
            System.out.println("Withdrawal successful!");
            return true;
        }

        System.out.println("Withdrawal failed! Minimum balance of Rs. 1000 must be maintained.");
        return false;
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }
}
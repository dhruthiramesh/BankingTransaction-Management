package model;

public class CurrentAccount extends Account {

    private static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(String accountNumber, String holderName, double balance) {
        super(accountNumber, holderName, balance);
    }

    @Override
    public boolean withdraw(double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Invalid withdrawal amount.");
            return false;
        }

        if (balance - amount >= -OVERDRAFT_LIMIT) {
            balance -= amount;
            System.out.println("Withdrawal successful!");
            return true;
        }

        System.out.println("Withdrawal failed! Overdraft limit exceeded.");
        return false;
    }

    @Override
    public String getAccountType() {
        return "Current Account";
    }
}
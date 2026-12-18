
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

        if (!isValidAmount(amount)) {
            return false;
        }

        double newBalance = roundToPaise(balance - amount);

        if (newBalance >= MINIMUM_BALANCE) {
            balance = newBalance;
            return true;
        }

        return false;
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }
}

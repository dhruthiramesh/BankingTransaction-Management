
package model;

public class CurrentAccount extends Account {

    private static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(String accountNumber, String holderName, double balance) {
        super(accountNumber, holderName, balance);
    }

    @Override
    public boolean withdraw(double amount) {

        if (!isValidAmount(amount)) {
            return false;
        }

        double newBalance = roundToPaise(balance - amount);

        if (newBalance >= -OVERDRAFT_LIMIT) {
            balance = newBalance;
            return true;
        }

        return false;
    }

    @Override
    public String getAccountType() {
        return "Current Account";
    }
}

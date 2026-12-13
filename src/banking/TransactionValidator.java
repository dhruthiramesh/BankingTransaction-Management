
package banking;

public class TransactionValidator {

    // Validate transaction amount
    public static boolean isValidAmount(double amount) {
        return amount > 0 && Double.isFinite(amount);
    }

    // Validate account number
    public static boolean isValidAccountNumber(String accountNumber) {

        return accountNumber != null
                && !accountNumber.trim().isEmpty();
    }

    // Check whether source and destination accounts are different
    public static boolean areDifferentAccounts(
            String fromAccount, String toAccount) {

        return isValidAccountNumber(fromAccount)
                && isValidAccountNumber(toAccount)
                && !fromAccount.trim().equals(toAccount.trim());
    }
}

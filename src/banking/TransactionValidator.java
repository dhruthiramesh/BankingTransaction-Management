
package banking;

import model.Account;

public class TransactionValidator {

    // Validate transaction amount: positive, finite, at most 2 decimal places (paise)
    public static boolean isValidAmount(double amount) {
        return amount > 0 && Double.isFinite(amount)
                && Account.hasAtMostTwoDecimals(amount);
    }

    // Validate account number
    public static boolean isValidAccountNumber(String accountNumber) {

        return accountNumber != null
                && !accountNumber.trim().isEmpty();
    }

    // Check whether source and destination accounts are different
    // (account numbers are not case-sensitive: "acc1001" is the same as "ACC1001")
    public static boolean areDifferentAccounts(
            String fromAccount, String toAccount) {

        return isValidAccountNumber(fromAccount)
                && isValidAccountNumber(toAccount)
                && !fromAccount.trim().equalsIgnoreCase(toAccount.trim());
    }
}


package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable record of a single banking transaction
 * (deposit, withdrawal or transfer).
 */
public class Transaction {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private static int counter = 1001;

    private final String transactionId;
    private final String transactionType;
    private final String fromAccount;
    private final String toAccount;
    private final double amount;
    private final LocalDateTime dateTime;
    private final String status;

    public Transaction(String transactionType,
                       String fromAccount,
                       String toAccount,
                       double amount,
                       String status) {

        this.transactionId = "TXN" + counter++;
        this.transactionType = transactionType;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
        this.status = status;
    }

    // Getter methods (encapsulation: fields are private and final)
    public String getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getFromAccount() {
        return fromAccount;
    }

    public String getToAccount() {
        return toAccount;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getStatus() {
        return status;
    }

    public boolean isSuccessful() {
        return "SUCCESS".equals(status);
    }

    // True if the given account is the source or destination of this transaction
    public boolean involvesAccount(String accountNumber) {

        if (accountNumber == null) {
            return false;
        }

        String acc = accountNumber.trim();
        return acc.equalsIgnoreCase(fromAccount) || acc.equalsIgnoreCase(toAccount);
    }

    public void displayTransaction() {

        System.out.println("\nTransaction ID: " + transactionId);
        System.out.println("Type: " + transactionType);
        System.out.println("From Account: " + fromAccount);
        System.out.println("To Account: " + toAccount);
        System.out.printf("Amount: Rs. %.2f%n", amount);
        System.out.println("Date and Time: " + dateTime.format(FORMATTER));
        System.out.println("Status: " + status);
        System.out.println("--------------------------------");
    }

    @Override
    public String toString() {
        return String.format("%s | %-10s | %-8s -> %-8s | Rs. %10.2f | %s | %s",
                transactionId, transactionType, fromAccount, toAccount,
                amount, dateTime.format(FORMATTER), status);
    }
}

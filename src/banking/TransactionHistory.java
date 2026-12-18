
package banking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.Transaction;

/**
 * Stores every transaction made in the application using an ArrayList,
 * and provides overall and account-wise views of the history.
 */
public class TransactionHistory {

    private final List<Transaction> transactions;

    public TransactionHistory() {
        transactions = new ArrayList<>();
    }

    // Add a transaction to the history
    public void addTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }

        transactions.add(transaction);
    }

    // Read-only view of all transactions
    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // All transactions where the account is the source or destination
    public List<Transaction> getTransactionsForAccount(String accountNumber) {

        List<Transaction> result = new ArrayList<>();

        for (Transaction transaction : transactions) {
            if (transaction.involvesAccount(accountNumber)) {
                result.add(transaction);
            }
        }

        return result;
    }

    // Find a single transaction by its ID
    public Transaction findTransaction(String transactionId) {

        if (transactionId == null) {
            return null;
        }

        for (Transaction transaction : transactions) {
            if (transaction.getTransactionId().equalsIgnoreCase(transactionId.trim())) {
                return transaction;
            }
        }

        return null;
    }

    // Display all recorded transactions
    public void displayAllTransactions() {

        if (transactions.isEmpty()) {
            System.out.println("\nNo transactions recorded yet.");
            return;
        }

        System.out.println("\n========== TRANSACTION HISTORY ==========");

        for (Transaction transaction : transactions) {
            transaction.displayTransaction();
        }

        System.out.println("Total Transactions: " + transactions.size());
        System.out.println("=========================================");
    }

    // Display the transactions of one account (mini statement)
    public void displayAccountTransactions(String accountNumber) {

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            System.out.println("\nInvalid account number.");
            return;
        }

        String acc = accountNumber.trim().toUpperCase();
        List<Transaction> accountTransactions = getTransactionsForAccount(acc);

        if (accountTransactions.isEmpty()) {
            System.out.println("\nNo transactions found for account " + acc + ".");
            return;
        }

        double credited = 0;
        double debited = 0;

        System.out.println("\n===== TRANSACTIONS FOR " + acc + " =====");

        for (Transaction transaction : accountTransactions) {

            transaction.displayTransaction();

            if (transaction.isSuccessful()) {
                if (acc.equals(transaction.getToAccount())) {
                    credited += transaction.getAmount();
                }
                if (acc.equals(transaction.getFromAccount())) {
                    debited += transaction.getAmount();
                }
            }
        }

        System.out.println("Total Transactions : " + accountTransactions.size());
        System.out.printf("Total Credited     : Rs. %.2f%n", credited);
        System.out.printf("Total Debited      : Rs. %.2f%n", debited);
        System.out.println("=========================================");
    }

    // Return the total number of transactions
    public int getTransactionCount() {
        return transactions.size();
    }
}

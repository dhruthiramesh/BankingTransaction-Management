
package banking;

import java.util.ArrayList;
import java.util.List;

import model.Transaction;

public class TransactionHistory {

    private List<Transaction> transactions;

    public TransactionHistory() {
        transactions = new ArrayList<>();
    }

    // Add a transaction to the history
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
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

    // Return the total number of transactions
    public int getTransactionCount() {
        return transactions.size();
    }
}

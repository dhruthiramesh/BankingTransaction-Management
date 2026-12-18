
package banking;

import model.Account;
import model.Transaction;
import service.AccountService;

public class TransferService {

    private AccountService accountService;
    private TransactionHistory transactionHistory;

    public TransferService(AccountService accountService,
                           TransactionHistory transactionHistory) {
        this.accountService = accountService;
        this.transactionHistory = transactionHistory;
    }

    // Transfer money between two accounts
    public boolean transfer(String fromAccount,
                            String toAccount,
                            double amount) {

        // Validate account numbers
        if (!TransactionValidator.areDifferentAccounts(
                fromAccount, toAccount)) {
            System.out.println("Invalid accounts! Accounts must be different.");
            return false;
        }

        // Validate amount
        if (!TransactionValidator.isValidAmount(amount)) {
            System.out.println("Invalid transfer amount!");
            return false;
        }

        Account sender = accountService.findAccount(fromAccount);
        Account receiver = accountService.findAccount(toAccount);

        if (sender == null || receiver == null) {
            System.out.println("One or both accounts not found!");
            return false;
        }

        // Withdraw from sender
        if (!sender.withdraw(amount)) {
            System.out.println("Transfer failed! Insufficient balance.");

            transactionHistory.addTransaction(
                new Transaction("TRANSFER", fromAccount,
                                toAccount, amount, "FAILED")
            );

            return false;
        }

        // Deposit into receiver
        try {
            receiver.deposit(amount);

        } catch (IllegalArgumentException e) {

            // Refund sender if receiver deposit fails
            sender.deposit(amount);

            transactionHistory.addTransaction(
                new Transaction("TRANSFER", fromAccount,
                                toAccount, amount, "FAILED")
            );

            System.out.println("Transfer failed: " + e.getMessage());
            return false;
        }

        // Record successful transfer
        transactionHistory.addTransaction(
            new Transaction("TRANSFER", fromAccount,
                            toAccount, amount, "SUCCESS")
        );

        System.out.println("\nTransfer successful!");
        System.out.println("From Account: " + fromAccount);
        System.out.println("To Account: " + toAccount);
        System.out.println("Amount Transferred: Rs. " + amount);
        System.out.println("Sender Balance: Rs. " + sender.getBalance());
        System.out.println("Receiver Balance: Rs. " + receiver.getBalance());

        return true;
    }
}


package banking;

import model.Account;
import model.SavingsAccount;
import model.Transaction;
import service.AccountService;

public class BankingService {

    private AccountService accountService;
    private TransactionHistory transactionHistory;

    public BankingService(AccountService accountService,
                          TransactionHistory transactionHistory) {
        this.accountService = accountService;
        this.transactionHistory = transactionHistory;
    }

    // Deposit money
    public boolean deposit(String accountNumber, double amount) {

        Account account = accountService.findAccount(accountNumber);

        if (account == null) {
            System.out.println("Account not found!");
            return false;
        }

        try {
            account.deposit(amount);

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }

        Transaction transaction = new Transaction("DEPOSIT", "-",
                account.getAccountNumber(), amount, "SUCCESS");
        transactionHistory.addTransaction(transaction);

        System.out.println("Deposit successful! (" + transaction.getTransactionId() + ")");
        System.out.printf("New Balance: Rs. %.2f%n", account.getBalance());
        return true;
    }

    // Withdraw money
    public boolean withdraw(String accountNumber, double amount) {

        Account account = accountService.findAccount(accountNumber);

        if (account == null) {
            System.out.println("Account not found!");
            return false;
        }

        // Invalid amounts are rejected without being recorded (same as deposit)
        if (!TransactionValidator.isValidAmount(amount)) {
            System.out.println("Invalid withdrawal amount.");
            return false;
        }

        // Polymorphism: SavingsAccount or CurrentAccount rules are applied here
        boolean success = account.withdraw(amount);

        Transaction transaction = new Transaction("WITHDRAWAL",
                account.getAccountNumber(), "-", amount,
                success ? "SUCCESS" : "FAILED");
        transactionHistory.addTransaction(transaction);

        if (success) {
            System.out.println("Withdrawal successful! (" + transaction.getTransactionId() + ")");
            System.out.printf("New Balance: Rs. %.2f%n", account.getBalance());
            return true;
        }

        if (account instanceof SavingsAccount) {
            System.out.println("Withdrawal failed! Savings account must keep a minimum balance of Rs. 1000.");
        } else {
            System.out.println("Withdrawal failed! Overdraft limit of Rs. 5000 exceeded.");
        }

        return false;
    }

    // View account balance
    public double getBalance(String accountNumber) {

        Account account = accountService.findAccount(accountNumber);

        if (account == null) {
            System.out.println("Account not found!");
            return -1;
        }

        return account.getBalance();
    }
}

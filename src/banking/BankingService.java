
package banking;

import model.Account;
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

            transactionHistory.addTransaction(
                new Transaction("DEPOSIT", "-", accountNumber,
                                amount, "SUCCESS")
            );

            System.out.println("Deposit successful!");
            System.out.println("Balance: " + account.getBalance());
            return true;

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Withdraw money
    public boolean withdraw(String accountNumber, double amount) {

        Account account = accountService.findAccount(accountNumber);

        if (account == null) {
            System.out.println("Account not found!");
            return false;
        }

        boolean success = account.withdraw(amount);

        if (success) {

            transactionHistory.addTransaction(
                new Transaction("WITHDRAWAL", accountNumber, "-",
                                amount, "SUCCESS")
            );

            System.out.println("Withdrawal successful!");
            System.out.println("Balance: " + account.getBalance());
            return true;
        }

        System.out.println("Withdrawal failed!");

        transactionHistory.addTransaction(
            new Transaction("WITHDRAWAL", accountNumber, "-",
                            amount, "FAILED")
        );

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

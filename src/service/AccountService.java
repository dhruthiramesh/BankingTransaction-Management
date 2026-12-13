
package service;

import model.Account;
import model.SavingsAccount;
import model.CurrentAccount;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collection;

public class AccountService {

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    private int accountCounter = 1001;

    // Generate unique account number
    private String generateAccountNumber() {
        return "ACC" + accountCounter++;
    }

    // Create savings account
    public Account createSavingsAccount(String holderName, double initialBalance) {

        String accountNumber = generateAccountNumber();

        Account account = new SavingsAccount(
            accountNumber, holderName, initialBalance
        );

        accounts.put(accountNumber, account);

        System.out.println("\nSavings account created successfully!");
        System.out.println("Your account number is: " + accountNumber);

        return account;
    }

    // Create current account
    public Account createCurrentAccount(String holderName, double initialBalance) {

        String accountNumber = generateAccountNumber();

        Account account = new CurrentAccount(
            accountNumber, holderName, initialBalance
        );

        accounts.put(accountNumber, account);

        System.out.println("\nCurrent account created successfully!");
        System.out.println("Your account number is: " + accountNumber);

        return account;
    }

    // Find account using account number
    public Account findAccount(String accountNumber) {

        if (accountNumber == null) {
            return null;
        }

        return accounts.get(accountNumber.trim());
    }

    // Return all accounts
    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }

    // Display all accounts
    public void displayAllAccounts() {

        if (accounts.isEmpty()) {
            System.out.println("\nNo accounts found.");
            return;
        }

        System.out.println("\n===== ALL BANK ACCOUNTS =====");

        for (Account account : accounts.values()) {
            account.displayAccountDetails();
        }
    }
}

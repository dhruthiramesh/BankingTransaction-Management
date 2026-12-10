package service;

import model.Account;
import model.SavingsAccount;
import model.CurrentAccount;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collection;

public class AccountService {

    private Map<String, Account> accounts = new LinkedHashMap<>();

    private int accountCounter = 1001;

    private String generateAccountNumber() {
        return "ACC" + accountCounter++;
    }

    public Account createSavingsAccount(String holderName, double initialBalance) {

        String accountNumber = generateAccountNumber();

        Account account = new SavingsAccount(
            accountNumber, holderName, initialBalance
        );

        accounts.put(accountNumber, account);

        System.out.println("Savings account created successfully!");
        System.out.println("Your account number is: " + accountNumber);

        return account;
    }

    public Account createCurrentAccount(String holderName, double initialBalance) {

        String accountNumber = generateAccountNumber();

        Account account = new CurrentAccount(
            accountNumber, holderName, initialBalance
        );

        accounts.put(accountNumber, account);

        System.out.println("Current account created successfully!");
        System.out.println("Your account number is: " + accountNumber);

        return account;
    }

    public Account findAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }

    public void displayAllAccounts() {

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (Account account : accounts.values()) {
            account.displayAccountDetails();
        }
    }
}
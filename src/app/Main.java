
package app;

import java.util.Scanner;

import banking.BankingService;
import banking.TransferService;
import banking.TransactionHistory;
import model.Account;
import model.Transaction;
import service.AccountService;

public class Main {

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        AccountService accountService = new AccountService();

        // One shared transaction history for the entire application
        TransactionHistory transactionHistory = new TransactionHistory();

        BankingService bankingService =
                new BankingService(accountService, transactionHistory);

        TransferService transferService =
                new TransferService(accountService, transactionHistory);

        int choice;

        do {
            System.out.println("\n========================================");
            System.out.println("   BANKING TRANSACTION MANAGEMENT SYSTEM");
            System.out.println("========================================");
            System.out.println("1. Create Savings Account");
            System.out.println("2. Create Current Account");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. View Account Details");
            System.out.println("6. View All Accounts");
            System.out.println("7. Transfer Money");
            System.out.println("8. View Transaction History");
            System.out.println("9. View Account Transaction History");
            System.out.println("10. Search Transaction by ID");
            System.out.println("0. Exit");
            System.out.println("========================================");

            choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1: {
                    System.out.println("\n--- Create Savings Account ---");

                    String name = readText("Enter account holder name: ");
                    double balance = readDouble("Enter initial balance: ");

                    try {
                        Account account =
                                accountService.createSavingsAccount(name, balance);

                        account.displayAccountDetails();

                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }

                case 2: {
                    System.out.println("\n--- Create Current Account ---");

                    String name = readText("Enter account holder name: ");
                    double balance = readDouble("Enter initial balance: ");

                    try {
                        Account account =
                                accountService.createCurrentAccount(name, balance);

                        account.displayAccountDetails();

                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                }

                case 3: {
                    System.out.println("\n--- Deposit Money ---");

                    String accountNumber = readText("Enter account number: ");
                    double amount = readDouble("Enter deposit amount: ");

                    bankingService.deposit(accountNumber, amount);
                    break;
                }

                case 4: {
                    System.out.println("\n--- Withdraw Money ---");

                    String accountNumber = readText("Enter account number: ");
                    double amount = readDouble("Enter withdrawal amount: ");

                    bankingService.withdraw(accountNumber, amount);
                    break;
                }

                case 5: {
                    System.out.println("\n--- Account Details ---");

                    String accountNumber = readText("Enter account number: ");
                    Account account = accountService.findAccount(accountNumber);

                    if (account != null) {
                        account.displayAccountDetails();
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;
                }

                case 6: {
                    System.out.println("\n--- All Bank Accounts ---");
                    accountService.displayAllAccounts();
                    break;
                }

                case 7: {
                    System.out.println("\n--- Fund Transfer ---");

                    String fromAccount =
                            readText("Enter sender account number: ");

                    String toAccount =
                            readText("Enter receiver account number: ");

                    double amount =
                            readDouble("Enter transfer amount: ");

                    transferService.transfer(fromAccount, toAccount, amount);
                    break;
                }

                case 8: {
                    System.out.println("\n--- Transaction History ---");
                    transactionHistory.displayAllTransactions();
                    break;
                }

                case 9: {
                    System.out.println("\n--- Account Transaction History ---");

                    String accountNumber = readText("Enter account number: ");

                    if (accountService.findAccount(accountNumber) == null) {
                        System.out.println("Account not found!");
                    } else {
                        transactionHistory.displayAccountTransactions(accountNumber);
                    }
                    break;
                }

                case 10: {
                    System.out.println("\n--- Search Transaction ---");

                    String transactionId = readText("Enter transaction ID (e.g. TXN1001): ");
                    Transaction transaction =
                            transactionHistory.findTransaction(transactionId);

                    if (transaction != null) {
                        transaction.displayTransaction();
                    } else {
                        System.out.println("Transaction not found!");
                    }
                    break;
                }

                case 0:
                    System.out.println("\nThank you for using our");
                    System.out.println("Banking Transaction Management System!");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 0);

        sc.close();
    }

    // Read one line; exit cleanly if the input ends (e.g. Ctrl+D / Ctrl+Z)
    private static String nextLine() {
        if (!sc.hasNextLine()) {
            System.out.println("\nInput closed. Exiting the application.");
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Double.parseDouble(nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    private static String readText(String message) {
        System.out.print(message);
        return nextLine();
    }
}

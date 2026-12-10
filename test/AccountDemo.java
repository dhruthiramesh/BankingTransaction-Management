import model.Account;
import service.AccountService;

public class AccountDemo {

    public static void main(String[] args) {

        AccountService accountService = new AccountService();

        System.out.println("BANKING AND TRANSACTION MANAGEMENT SYSTEM");
        System.out.println();

        // Create a savings account
        Account savings = accountService.createSavingsAccount(
            "Rahul", 5000
        );

        System.out.println();

        // Create a current account
        Account current = accountService.createCurrentAccount(
            "Priya", 3000
        );

        System.out.println();

        // Deposit money
        System.out.println("Depositing Rs. 1000 into savings account:");
        savings.deposit(1000);

        System.out.println();

        // Withdraw money
        System.out.println("Withdrawing Rs. 2000 from savings account:");
        savings.withdraw(2000);

        System.out.println();

        // Test minimum balance restriction
        System.out.println("Trying to withdraw Rs. 4000 from savings account:");
        savings.withdraw(4000);

        System.out.println();

        // Test current account overdraft
        System.out.println("Withdrawing Rs. 7000 from current account:");
        current.withdraw(7000);

        System.out.println();

        // Display all accounts
        System.out.println("ALL ACCOUNT DETAILS:");
        accountService.displayAllAccounts();
    }
}
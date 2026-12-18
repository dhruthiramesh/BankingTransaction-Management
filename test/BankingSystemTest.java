import java.util.List;

import banking.BankingService;
import banking.TransactionHistory;
import banking.TransferService;
import model.Account;
import model.Transaction;
import service.AccountService;

/**
 * End-to-end test of all three modules working together.
 * Runs without any external library:
 *   javac -d out src/model/*.java src/service/*.java src/banking/*.java src/app/*.java test/BankingSystemTest.java
 *   java -cp out BankingSystemTest
 */
public class BankingSystemTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        AccountService accountService = new AccountService();
        TransactionHistory history = new TransactionHistory();
        BankingService banking = new BankingService(accountService, history);
        TransferService transfer = new TransferService(accountService, history);

        // ---------- Module 1: Account management ----------
        Account savings = accountService.createSavingsAccount("Rahul", 5000);
        Account current = accountService.createCurrentAccount("Priya", 3000);

        check("Savings account type", savings.getAccountType().equals("Savings Account"));
        check("Current account type", current.getAccountType().equals("Current Account"));
        check("Find account by number",
                accountService.findAccount(savings.getAccountNumber()) == savings);
        check("Savings needs Rs. 1000 opening balance",
                throwsIllegalArgument(() -> accountService.createSavingsAccount("Low", 500)));
        check("Empty holder name rejected",
                throwsIllegalArgument(() -> accountService.createCurrentAccount(" ", 100)));

        // ---------- Module 2: Banking operations ----------
        check("Deposit succeeds", banking.deposit(savings.getAccountNumber(), 1000));
        check("Balance after deposit", savings.getBalance() == 6000);
        check("Negative deposit rejected", !banking.deposit(savings.getAccountNumber(), -50));
        check("Deposit to unknown account rejected", !banking.deposit("ACC9999", 100));

        check("Withdrawal within limit succeeds", banking.withdraw(savings.getAccountNumber(), 2000));
        check("Savings keeps minimum balance",
                !banking.withdraw(savings.getAccountNumber(), 3500));
        check("Savings balance unchanged after failed withdrawal", savings.getBalance() == 4000);

        check("Current account overdraft allowed", banking.withdraw(current.getAccountNumber(), 7000));
        check("Current balance can go negative", current.getBalance() == -4000);
        check("Overdraft limit enforced", !banking.withdraw(current.getAccountNumber(), 2000));

        check("Transfer succeeds",
                transfer.transfer(savings.getAccountNumber(), current.getAccountNumber(), 1500));
        check("Sender debited", savings.getBalance() == 2500);
        check("Receiver credited", current.getBalance() == -2500);
        check("Transfer to same account rejected",
                !transfer.transfer(savings.getAccountNumber(), savings.getAccountNumber(), 10));
        check("Transfer over limit fails and changes nothing",
                !transfer.transfer(savings.getAccountNumber(), current.getAccountNumber(), 5000)
                        && savings.getBalance() == 2500 && current.getBalance() == -2500);

        // ---------- Module 3: Transaction records ----------
        // Recorded: deposit, 2 withdrawals (1 failed), 2 current withdrawals (1 failed),
        // 1 successful transfer, 1 failed transfer = 7
        check("All transactions recorded", history.getTransactionCount() == 7);

        List<Transaction> savingsTxns =
                history.getTransactionsForAccount(savings.getAccountNumber());
        check("Account-wise history for savings", savingsTxns.size() == 5);
        check("Account-wise history for current",
                history.getTransactionsForAccount(current.getAccountNumber()).size() == 4);
        check("Unknown account has no history",
                history.getTransactionsForAccount("ACC9999").isEmpty());

        Transaction first = history.getAllTransactions().get(0);
        check("Transaction fields stored",
                first.getTransactionType().equals("DEPOSIT")
                        && first.getAmount() == 1000
                        && first.isSuccessful()
                        && first.getDateTime() != null);
        check("Find transaction by ID",
                history.findTransaction(first.getTransactionId()) == first);
        check("History list is read-only",
                throwsUnsupported(() -> history.getAllTransactions().clear()));

        long failedCount = history.getAllTransactions().stream()
                .filter(t -> !t.isSuccessful()).count();
        check("Failed transactions recorded with FAILED status", failedCount == 3);

        System.out.println("\n========================================");
        System.out.println("Tests passed: " + passed + ", failed: " + failed);
        System.out.println("========================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static boolean throwsIllegalArgument(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static boolean throwsUnsupported(Runnable action) {
        try {
            action.run();
            return false;
        } catch (UnsupportedOperationException e) {
            return true;
        }
    }
}

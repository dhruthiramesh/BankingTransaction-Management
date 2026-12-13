
package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private static int counter = 1001;

    private String transactionId;
    private String transactionType;
    private String fromAccount;
    private String toAccount;
    private double amount;
    private LocalDateTime dateTime;
    private String status;

    public Transaction(String transactionType,
                       String fromAccount,
                       String toAccount,
                       double amount,
                       String status) {

        this.transactionId = "TXN" + counter++;
        this.transactionType = transactionType;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
        this.status = status;
    }

    public void displayTransaction() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.println("\nTransaction ID: " + transactionId);
        System.out.println("Type: " + transactionType);
        System.out.println("From Account: " + fromAccount);
        System.out.println("To Account: " + toAccount);
        System.out.println("Amount: Rs. " + amount);
        System.out.println("Date and Time: " + dateTime.format(formatter));
        System.out.println("Status: " + status);
        System.out.println("--------------------------------");
    }
}

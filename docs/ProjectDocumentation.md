# Project Documentation – Banking and Transaction Management System

## 1. Objective

Develop a Java-based banking application that supports Savings and Current accounts, deposits,
withdrawals, fund transfers and transaction history using Object-Oriented Programming concepts.

## 2. System design

The application is split into three modules, each developed by one team member on its own Git
branch and integrated through `main`.

```
                 +------------------+
                 |   app.Main       |   menu-driven user interface (Module 3)
                 +--------+---------+
                          |
        +-----------------+------------------+
        |                 |                  |
+-------v-------+ +-------v--------+ +-------v-----------+
| AccountService| | BankingService | | TransactionHistory|
|  (Module 1)   | | TransferService| |    (Module 3)     |
|               | |  (Module 2)    | |                   |
+-------+-------+ +-------+--------+ +-------^-----------+
        |                 |  records every   |
        |                 +------------------+
        v                     Transaction
+----------------+
| Account (abs.) |
|  ├ Savings     |
|  └ Current     |
+----------------+
```

### Module 1 – Account Management (`feature/account-management`)

| Class | Responsibility |
|---|---|
| `model.Account` | Abstract base class: account number, holder name, balance; `deposit()`; abstract `withdraw()` and `getAccountType()` |
| `model.SavingsAccount` | Minimum opening/maintained balance of Rs. 1000 |
| `model.CurrentAccount` | Overdraft facility up to Rs. 5000 |
| `service.AccountService` | Account manager: generates account numbers, creates and searches accounts |

### Module 2 – Banking Operations (`feature/banking-operations`)

| Class | Responsibility |
|---|---|
| `banking.BankingService` | Deposit, withdraw and balance enquiry; records each operation |
| `banking.TransferService` | Fund transfer between two accounts; rolls back the debit if the credit fails |
| `banking.TransactionValidator` | Validates amounts and account numbers; blocks transfers to the same account |

### Module 3 – Transaction Records & Main Application (`feature/transaction-history`)

| Class | Responsibility |
|---|---|
| `model.Transaction` | Immutable record: transaction ID (`TXN1001`…), type, source, destination, amount, date/time, status |
| `banking.TransactionHistory` | `ArrayList` of all transactions; display all, account-wise history with credit/debit totals, search by ID |
| `app.Main` | Menu-driven interface that integrates all three modules |
| `test/BankingSystemTest` | End-to-end tests of the integrated application |

## 3. OOPS concepts

| Concept | Implementation |
|---|---|
| Encapsulation | Private fields with getters in `Transaction`; protected fields in `Account` changed only through `deposit()`/`withdraw()` |
| Inheritance | `SavingsAccount` and `CurrentAccount` extend `Account` |
| Polymorphism | `Account` references call the correct `withdraw()` at runtime |
| Abstraction | `Account` is abstract and cannot be instantiated |
| Method overriding | `withdraw()` and `getAccountType()` overridden in each account type |
| Collections | `LinkedHashMap<String, Account>` for accounts, `ArrayList<Transaction>` for history |

## 4. Business rules

| Rule | Savings | Current |
|---|---|---|
| Minimum opening balance | Rs. 1000 | Rs. 0 |
| Withdrawal limit | Balance must stay ≥ Rs. 1000 | Balance may go down to −Rs. 5000 |
| Deposit | Any positive amount | Any positive amount |

- Amounts must be positive, with at most 2 decimal places (rupees and paise); balances are
  rounded to paise after every operation.
- Account numbers are generated as `ACC1001`, `ACC1002`, … A rejected account (for example a
  savings account opened with less than Rs. 1000) does not use up a number.
- Account numbers are not case-sensitive: `acc1001` and `ACC1001` are the same account.
- Transfers require two different, existing accounts.
- Every valid deposit, withdrawal and transfer attempt is recorded with status `SUCCESS` or
  `FAILED` (for example a withdrawal refused by the minimum-balance rule). Requests with an
  invalid amount or an unknown account are rejected and not recorded.

## 5. Sample run (summarised)

```
1. Create Savings Account      -> Asha, 5000      -> ACC1001
2. Create Current Account      -> Ravi, 3000      -> ACC1002
3. Deposit Money               -> ACC1001, 500    -> Deposit successful! (TXN1001)  New Balance: Rs. 5500.00
4. Withdraw Money              -> ACC1001, 9000   -> Withdrawal failed! Savings account must keep a minimum balance of Rs. 1000.
7. Transfer Money              -> ACC1001 -> ACC1002, 1000 -> Transfer successful! (TXN1003)
9. Account Transaction History -> ACC1001
   ===== TRANSACTIONS FOR ACC1001 =====
   TXN1001 DEPOSIT     SUCCESS  Rs. 500.00
   TXN1002 WITHDRAWAL  FAILED   Rs. 9000.00
   TXN1003 TRANSFER    SUCCESS  Rs. 1000.00
   Total Transactions : 3
   Total Credited     : Rs. 500.00
   Total Debited      : Rs. 1000.00
```

## 6. Testing

`test/BankingSystemTest.java` checks 37 cases across all three modules: account creation rules,
deposits, withdrawal limits for both account types, transfers (including rejected ones), the
transaction history and account-wise history, and edge cases such as lowercase account numbers,
amounts with more than 2 decimal places and exact minimum-balance/overdraft limits.

```bash
javac -d out src/model/*.java src/service/*.java src/banking/*.java src/app/*.java test/BankingSystemTest.java
java -cp out BankingSystemTest
```

The web version has the same scenarios in `web/bank.test.js` (30 cases):

```bash
node web/bank.test.js
```

## 7. Web version

The `web/` folder contains a browser version deployed on Vercel. `web/bank.js` contains the same
classes and rules as the Java code (`Account`, `SavingsAccount`, `CurrentAccount`,
`AccountService`, `BankingService`, `TransferService`, `TransactionValidator`, `Transaction`,
`TransactionHistory`), and `web/app.js` is the user interface. It supports every menu option of
the console application: opening accounts, deposit, withdrawal, transfer, viewing accounts, the
full and account-wise transaction history, and searching by transaction ID. Data is stored in the
browser's local storage.

## 8. Git workflow

1. Each member created a feature branch from `main`.
2. Each member committed their own module with meaningful commit messages.
3. Branches were pushed to GitHub and merged into `main`.
4. Member 3 integrated the modules in `Main.java` and tested the complete application.

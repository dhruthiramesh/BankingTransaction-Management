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

- Amounts must be positive and finite.
- Transfers require two different, existing accounts.
- Every deposit, withdrawal and transfer is recorded with status `SUCCESS` or `FAILED`.

## 5. Sample run

```
1. Create Savings Account      -> Asha, 5000      -> ACC1001
2. Create Current Account      -> Ravi, 3000      -> ACC1002
3. Deposit Money               -> ACC1001, 500    -> Balance: 5500.0
4. Withdraw Money              -> ACC1001, 9000   -> Withdrawal failed! (minimum balance)
7. Transfer Money              -> ACC1001 -> ACC1002, 1000 -> Transfer successful!
9. Account Transaction History -> ACC1001
   ===== TRANSACTIONS FOR ACC1001 =====
   TXN1001 DEPOSIT     SUCCESS  Rs. 500.00
   TXN1002 WITHDRAWAL  FAILED   Rs. 9000.00
   TXN1003 TRANSFER    SUCCESS  Rs. 1000.00
   Total Credited : Rs. 500.00
   Total Debited  : Rs. 1000.00
```

## 6. Testing

`test/BankingSystemTest.java` checks 28 cases across all three modules: account creation rules,
deposits, withdrawal limits for both account types, transfers (including rejected and rolled-back
ones), and that the transaction history and account-wise history record every operation correctly.

```bash
javac -d out src/model/*.java src/service/*.java src/banking/*.java src/app/*.java test/BankingSystemTest.java
java -cp out BankingSystemTest
```

## 7. Git workflow

1. Each member created a feature branch from `main`.
2. Each member committed their own module with meaningful commit messages.
3. Branches were pushed to GitHub and merged into `main` through pull requests.
4. Member 3 integrated the modules in `Main.java` and tested the complete application.

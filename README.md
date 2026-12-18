# Banking and Transaction Management System

A menu-driven Java console application that supports **Savings** and **Current** accounts with
deposits, withdrawals, fund transfers and a complete transaction history, built to demonstrate
Object-Oriented Programming concepts (2nd-year OOPS with Java project).

**Live web version:** https://banking-transaction-management-two.vercel.app

## Features

- Create Savings and Current accounts (auto-generated account numbers `ACC1001`, `ACC1002`, …;
  account numbers are not case-sensitive)
- Deposit and withdraw money with account-specific rules
  - Savings: minimum opening and maintained balance of Rs. 1000
  - Current: overdraft up to Rs. 5000
- Transfer funds between accounts (atomic: both debit and credit happen, or neither)
- Validation of account numbers and amounts (no negative or zero amounts, at most 2 decimal places)
- Full transaction history with ID, type, source, destination, amount, date/time and status
- Account-wise transaction history (mini statement with total credited/debited)
- Search a transaction by its ID

## OOPS concepts used

| Concept | Where |
|---|---|
| Abstraction | Abstract `Account` class with abstract `withdraw()` and `getAccountType()` |
| Inheritance | `SavingsAccount` and `CurrentAccount` extend `Account` |
| Polymorphism / Method overriding | Each account type overrides `withdraw()` with its own rules |
| Encapsulation | Private/protected fields exposed through getters (`Account`, `Transaction`) |
| Collections | `LinkedHashMap` for accounts, `ArrayList` for transactions |

## Project structure

```
src/
├── model/
│   ├── Account.java            (Member 1)
│   ├── SavingsAccount.java     (Member 1)
│   ├── CurrentAccount.java     (Member 1)
│   └── Transaction.java        (Member 3)
├── service/
│   └── AccountService.java     (Member 1 – account manager: create and search accounts)
├── banking/
│   ├── BankingService.java     (Member 2)
│   ├── TransferService.java    (Member 2)
│   ├── TransactionValidator.java (Member 2)
│   └── TransactionHistory.java (Member 3)
└── app/
    └── Main.java               (Member 3 – menu and integration)
test/
├── AccountDemo.java            (Member 1)
└── BankingSystemTest.java      (Member 3 – end-to-end tests)
docs/
└── ProjectDocumentation.md
web/                            (browser version, deployed on Vercel)
├── index.html, style.css, app.js
├── bank.js                     (same classes and rules as the Java code)
└── bank.test.js
vercel.json
```

## How to run

Requires JDK 8 or later.

```bash
javac -d out src/model/*.java src/service/*.java src/banking/*.java src/app/*.java
java -cp out app.Main
```

### Run the tests

```bash
javac -d out src/model/*.java src/service/*.java src/banking/*.java src/app/*.java test/BankingSystemTest.java
java -cp out BankingSystemTest
```

## Main menu

```
1. Create Savings Account
2. Create Current Account
3. Deposit Money
4. Withdraw Money
5. View Account Details
6. View All Accounts
7. Transfer Money
8. View Transaction History
9. View Account Transaction History
10. Search Transaction by ID
0. Exit
```

## Web version

The `web/` folder has a browser version of the same application, deployed on Vercel at
https://banking-transaction-management-two.vercel.app.
`web/bank.js` mirrors the Java classes one to one (`Account`, `SavingsAccount`, `CurrentAccount`,
`AccountService`, `BankingService`, `TransferService`, `TransactionValidator`, `Transaction`,
`TransactionHistory`) with the same rules; `web/app.js` is the user interface. Data is saved in the
browser's local storage.

```bash
node web/bank.test.js        # logic tests (same scenarios as the Java tests)
```

To run it locally, open `web/index.html` in a browser. `vercel.json` publishes the `web/` folder.

## Team and branches

| Member | Branch | Module |
|---|---|---|
| Member 1 | `feature/account-management` | Account classes and account manager |
| Member 2 | `feature/banking-operations` | Deposits, withdrawals, transfers, validation |
| Member 3 | `feature/transaction-history` | Transaction records, main application, integration and testing |

See [docs/ProjectDocumentation.md](docs/ProjectDocumentation.md) for the full documentation.

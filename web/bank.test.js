// Same scenarios as test/BankingSystemTest.java, run with: node web/bank.test.js
const { Bank } = require("./bank.js");

let passed = 0, failed = 0;
const check = (name, cond) => {
  if (cond) { passed++; console.log("[PASS] " + name); }
  else { failed++; console.log("[FAIL] " + name); }
};
const throws = (fn) => { try { fn(); return false; } catch (e) { return true; } };

const bank = new Bank();
const savings = bank.accounts.createSavingsAccount("Rahul", 5000);
const current = bank.accounts.createCurrentAccount("Priya", 3000);
const S = savings.getAccountNumber(), C = current.getAccountNumber();

check("Account numbers", S === "ACC1001" && C === "ACC1002");
check("Savings needs Rs. 1000", throws(() => bank.accounts.createSavingsAccount("Low", 500)));
check("Failed creation does not use a number",
  bank.accounts.createCurrentAccount("Next", 0).getAccountNumber() === "ACC1003");
check("Empty name rejected", throws(() => bank.accounts.createCurrentAccount(" ", 10)));
check("Lookup is case-insensitive", bank.accounts.findAccount("acc1001") === savings);

check("Deposit", bank.banking.deposit(S, 1000).ok && savings.getBalance() === 6000);
check("Negative deposit rejected", !bank.banking.deposit(S, -5).ok);
check("Withdraw", bank.banking.withdraw(S, 2000).ok && savings.getBalance() === 4000);
check("Savings minimum balance kept", !bank.banking.withdraw(S, 3500).ok && savings.getBalance() === 4000);
check("Current overdraft", bank.banking.withdraw(C, 7000).ok && current.getBalance() === -4000);
check("Overdraft limit", !bank.banking.withdraw(C, 2000).ok);
check("Transfer", bank.transfers.transfer(S, C, 1500).ok
  && savings.getBalance() === 2500 && current.getBalance() === -2500);
check("Same-account transfer rejected", !bank.transfers.transfer(S, S, 10).ok);
check("Failed transfer changes nothing", !bank.transfers.transfer(S, C, 5000).ok
  && savings.getBalance() === 2500 && current.getBalance() === -2500);

check("All transactions recorded", bank.history.getTransactionCount() === 7);
check("Account-wise history", bank.history.getTransactionsForAccount(S).length === 5
  && bank.history.getTransactionsForAccount(C).length === 4);
const sum = bank.history.getAccountSummary(S);
check("Credited / debited totals", sum.credited === 1000 && sum.debited === 3500);
check("Search by ID", bank.history.findTransaction("txn1001").getTransactionType() === "DEPOSIT");
check("Failed transactions recorded",
  bank.history.getAllTransactions().filter((t) => !t.isSuccessful()).length === 3);

const restored = Bank.fromJSON(JSON.parse(JSON.stringify(bank.toJSON())));
check("Save and restore", restored.accounts.findAccount(S).getBalance() === 2500
  && restored.history.getTransactionCount() === 7
  && restored.accounts.findAccount(S).withdraw(2000) === false
  && restored.accounts.createCurrentAccount("New", 1).getAccountNumber() === "ACC1004");

console.log(`\nTests passed: ${passed}, failed: ${failed}`);
process.exit(failed ? 1 : 0);

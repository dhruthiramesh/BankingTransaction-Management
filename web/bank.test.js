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

// ---------- Edge cases (fresh bank), same as the Java tests ----------
const b2 = new Bank();
throws(() => b2.accounts.createSavingsAccount("Low", 500));
const a2 = b2.accounts.createSavingsAccount("Asha", 1000.70);
const c2 = b2.accounts.createCurrentAccount("Ravi", 0);
check("Rejected account does not skip a number",
  a2.getAccountNumber() === "ACC1001" && c2.getAccountNumber() === "ACC1002");
check("Account numbers are not case-sensitive", b2.accounts.findAccount(" acc1001 ") === a2);
check("Lowercase self-transfer rejected",
  !b2.transfers.transfer("ACC1001", "acc1001", 10).ok && a2.getBalance() === 1000.70);
check("Negative withdrawal rejected and not recorded",
  !b2.banking.withdraw("ACC1001", -50).ok && b2.history.getTransactionCount() === 0);
check("More than 2 decimal places rejected",
  !b2.banking.deposit("ACC1002", 0.001).ok && !b2.banking.withdraw("ACC1002", 0.005).ok
  && !b2.transfers.transfer("ACC1001", "ACC1002", 1.234).ok
  && throws(() => b2.accounts.createCurrentAccount("X", 10.555))
  && b2.history.getTransactionCount() === 0);
check("Savings can withdraw down to exactly Rs. 1000",
  b2.banking.withdraw("acc1001", 0.70).ok && a2.getBalance() === 1000);
b2.banking.deposit("ACC1002", 0.1);
b2.banking.deposit("ACC1002", 0.2);
check("Balances are rounded to paise", c2.getBalance() === 0.3);
check("History stores the real account number",
  b2.history.getTransactionsForAccount("ACC1001")[0].getFromAccount() === "ACC1001");
check("Current overdraft limit is exact",
  b2.banking.withdraw("ACC1002", 5000.30).ok && c2.getBalance() === -5000
  && !b2.banking.withdraw("ACC1002", 0.01).ok);
check("No negative zero balance", (() => {
  const b3 = new Bank(); const x = b3.accounts.createCurrentAccount("Z", 0.5);
  b3.banking.withdraw(x.getAccountNumber(), 0.5); return Object.is(x.getBalance(), 0);
})());

console.log(`\nTests passed: ${passed}, failed: ${failed}`);
process.exit(failed ? 1 : 0);

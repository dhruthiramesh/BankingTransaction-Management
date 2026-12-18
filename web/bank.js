/*
 * Banking and Transaction Management System - web version.
 * These classes mirror the Java classes in src/ one to one, with the same rules.
 */

// ---------- model.Account (abstract) ----------
class Account {
  constructor(accountNumber, holderName, balance) {
    if (new.target === Account) {
      throw new Error("Account is abstract and cannot be instantiated.");
    }
    if (!accountNumber || !String(accountNumber).trim()) {
      throw new Error("Invalid account number.");
    }
    if (!holderName || !String(holderName).trim()) {
      throw new Error("Account holder name cannot be empty.");
    }
    if (!Number.isFinite(balance) || balance < 0 || !Account.hasAtMostTwoDecimals(balance)) {
      throw new Error("Invalid initial balance.");
    }
    this._accountNumber = accountNumber;
    this._holderName = String(holderName).trim();
    this._balance = balance;
  }

  // Money is handled in rupees and paise: at most 2 decimal places
  static hasAtMostTwoDecimals(value) {
    return Number.isFinite(value) && Math.abs(value * 100 - Math.round(value * 100)) < 1e-6;
  }

  // Round to paise so repeated operations do not build up floating-point errors
  static roundToPaise(value) {
    return Math.round(value * 100) / 100 + 0; // "+ 0" turns -0 into 0
  }

  // A valid amount for a deposit or withdrawal: positive, finite, at most 2 decimals
  static isValidAmount(amount) {
    return Number.isFinite(amount) && amount > 0 && Account.hasAtMostTwoDecimals(amount);
  }

  deposit(amount) {
    if (!Account.isValidAmount(amount)) {
      throw new Error("Invalid deposit amount.");
    }
    if (!Number.isFinite(this._balance + amount)) {
      throw new Error("Balance limit exceeded.");
    }
    this._balance = Account.roundToPaise(this._balance + amount);
  }

  // Overridden by each account type (polymorphism)
  withdraw(amount) {
    throw new Error("withdraw() must be implemented by subclasses.");
  }

  getAccountType() {
    throw new Error("getAccountType() must be implemented by subclasses.");
  }

  getAccountNumber() { return this._accountNumber; }
  getHolderName() { return this._holderName; }
  getBalance() { return this._balance; }

  toJSON() {
    return { type: this.getAccountType(), accountNumber: this._accountNumber,
             holderName: this._holderName, balance: this._balance };
  }
}

// ---------- model.SavingsAccount ----------
class SavingsAccount extends Account {
  static MINIMUM_BALANCE = 1000;

  constructor(accountNumber, holderName, balance) {
    super(accountNumber, holderName, balance);
    if (balance < SavingsAccount.MINIMUM_BALANCE) {
      throw new Error("Savings account requires a minimum opening balance of Rs. 1000.");
    }
  }

  withdraw(amount) {
    if (!Account.isValidAmount(amount)) return false;
    const newBalance = Account.roundToPaise(this._balance - amount);
    if (newBalance >= SavingsAccount.MINIMUM_BALANCE) {
      this._balance = newBalance;
      return true;
    }
    return false;
  }

  getAccountType() { return "Savings Account"; }
}

// ---------- model.CurrentAccount ----------
class CurrentAccount extends Account {
  static OVERDRAFT_LIMIT = 5000;

  withdraw(amount) {
    if (!Account.isValidAmount(amount)) return false;
    const newBalance = Account.roundToPaise(this._balance - amount);
    if (newBalance >= -CurrentAccount.OVERDRAFT_LIMIT) {
      this._balance = newBalance;
      return true;
    }
    return false;
  }

  getAccountType() { return "Current Account"; }
}

// ---------- model.Transaction ----------
class Transaction {
  constructor(id, transactionType, fromAccount, toAccount, amount, status, dateTime) {
    this._transactionId = id;
    this._transactionType = transactionType;
    this._fromAccount = fromAccount;
    this._toAccount = toAccount;
    this._amount = amount;
    this._status = status;
    this._dateTime = dateTime || new Date().toISOString();
    Object.freeze(this);
  }

  getTransactionId() { return this._transactionId; }
  getTransactionType() { return this._transactionType; }
  getFromAccount() { return this._fromAccount; }
  getToAccount() { return this._toAccount; }
  getAmount() { return this._amount; }
  getDateTime() { return this._dateTime; }
  getStatus() { return this._status; }
  isSuccessful() { return this._status === "SUCCESS"; }

  involvesAccount(accountNumber) {
    if (accountNumber == null) return false;
    const acc = String(accountNumber).trim().toUpperCase();
    return acc === this._fromAccount || acc === this._toAccount;
  }

  toJSON() {
    return { id: this._transactionId, type: this._transactionType, from: this._fromAccount,
             to: this._toAccount, amount: this._amount, status: this._status,
             dateTime: this._dateTime };
  }
}

// ---------- banking.TransactionHistory ----------
class TransactionHistory {
  constructor() {
    this._transactions = [];
    this._counter = 1001;
  }

  record(type, from, to, amount, status) {
    const t = new Transaction("TXN" + this._counter++, type, from, to, amount, status);
    this._transactions.push(t);
    return t;
  }

  getAllTransactions() { return this._transactions.slice(); }

  getTransactionsForAccount(accountNumber) {
    return this._transactions.filter((t) => t.involvesAccount(accountNumber));
  }

  findTransaction(transactionId) {
    if (!transactionId) return null;
    const id = String(transactionId).trim().toUpperCase();
    return this._transactions.find((t) => t.getTransactionId() === id) || null;
  }

  // Total credited / debited for an account (successful transactions only)
  getAccountSummary(accountNumber) {
    const acc = String(accountNumber).trim().toUpperCase();
    let credited = 0, debited = 0;
    for (const t of this.getTransactionsForAccount(acc)) {
      if (!t.isSuccessful()) continue;
      if (t.getToAccount() === acc) credited += t.getAmount();
      if (t.getFromAccount() === acc) debited += t.getAmount();
    }
    return { credited, debited };
  }

  getTransactionCount() { return this._transactions.length; }
}

// ---------- service.AccountService (account manager) ----------
class AccountService {
  constructor() {
    this._accounts = new Map();
    this._accountCounter = 1001;
  }

  _generateAccountNumber() { return "ACC" + this._accountCounter++; }

  createSavingsAccount(holderName, initialBalance) {
    const account = new SavingsAccount(this._peekNumber(), holderName, initialBalance);
    return this._register(account);
  }

  createCurrentAccount(holderName, initialBalance) {
    const account = new CurrentAccount(this._peekNumber(), holderName, initialBalance);
    return this._register(account);
  }

  // Number is only used up once the account is valid
  _peekNumber() { return "ACC" + this._accountCounter; }

  _register(account) {
    this._generateAccountNumber();
    this._accounts.set(account.getAccountNumber(), account);
    return account;
  }

  findAccount(accountNumber) {
    if (accountNumber == null) return null;
    return this._accounts.get(String(accountNumber).trim().toUpperCase()) || null;
  }

  getAllAccounts() { return Array.from(this._accounts.values()); }
}

// ---------- banking.TransactionValidator ----------
const TransactionValidator = {
  isValidAmount(amount) { return Account.isValidAmount(amount); },
  isValidAccountNumber(acc) { return acc != null && String(acc).trim() !== ""; },
  areDifferentAccounts(from, to) {
    return this.isValidAccountNumber(from) && this.isValidAccountNumber(to)
      && String(from).trim().toUpperCase() !== String(to).trim().toUpperCase();
  },
};

// ---------- banking.BankingService ----------
class BankingService {
  constructor(accountService, history) {
    this._accounts = accountService;
    this._history = history;
  }

  deposit(accountNumber, amount) {
    const account = this._accounts.findAccount(accountNumber);
    if (!account) return { ok: false, message: "Account not found!" };
    try {
      account.deposit(amount);
    } catch (e) {
      return { ok: false, message: e.message };
    }
    const t = this._history.record("DEPOSIT", "-", account.getAccountNumber(), amount, "SUCCESS");
    return { ok: true, message: "Deposit successful!", account, transaction: t };
  }

  withdraw(accountNumber, amount) {
    const account = this._accounts.findAccount(accountNumber);
    if (!account) return { ok: false, message: "Account not found!" };
    if (!TransactionValidator.isValidAmount(amount)) {
      return { ok: false, message: "Invalid withdrawal amount." };
    }
    const acc = account.getAccountNumber();
    if (account.withdraw(amount)) {
      const t = this._history.record("WITHDRAWAL", acc, "-", amount, "SUCCESS");
      return { ok: true, message: "Withdrawal successful!", account, transaction: t };
    }
    const t = this._history.record("WITHDRAWAL", acc, "-", amount, "FAILED");
    const reason = account instanceof SavingsAccount
      ? "Savings account must keep a minimum balance of Rs. 1000."
      : "Overdraft limit of Rs. 5000 exceeded.";
    return { ok: false, message: "Withdrawal failed! " + reason, account, transaction: t };
  }
}

// ---------- banking.TransferService ----------
class TransferService {
  constructor(accountService, history) {
    this._accounts = accountService;
    this._history = history;
  }

  transfer(fromAccount, toAccount, amount) {
    if (!TransactionValidator.areDifferentAccounts(fromAccount, toAccount)) {
      return { ok: false, message: "Invalid accounts! Accounts must be different." };
    }
    if (!TransactionValidator.isValidAmount(amount)) {
      return { ok: false, message: "Invalid transfer amount!" };
    }
    const sender = this._accounts.findAccount(fromAccount);
    const receiver = this._accounts.findAccount(toAccount);
    if (!sender || !receiver) {
      return { ok: false, message: "One or both accounts not found!" };
    }
    const from = sender.getAccountNumber(), to = receiver.getAccountNumber();

    if (!sender.withdraw(amount)) {
      const t = this._history.record("TRANSFER", from, to, amount, "FAILED");
      return { ok: false, message: "Transfer failed! Insufficient balance.", transaction: t };
    }
    try {
      receiver.deposit(amount);
    } catch (e) {
      sender.deposit(amount); // roll back: transfer is atomic
      const t = this._history.record("TRANSFER", from, to, amount, "FAILED");
      return { ok: false, message: "Transfer failed: " + e.message, transaction: t };
    }
    const t = this._history.record("TRANSFER", from, to, amount, "SUCCESS");
    return { ok: true, message: "Transfer successful!", sender, receiver, transaction: t };
  }
}

// ---------- Bank: wires the three modules together (like app.Main) ----------
class Bank {
  constructor() {
    this.accounts = new AccountService();
    this.history = new TransactionHistory();
    this.banking = new BankingService(this.accounts, this.history);
    this.transfers = new TransferService(this.accounts, this.history);
  }

  toJSON() {
    return {
      accountCounter: this.accounts._accountCounter,
      txnCounter: this.history._counter,
      accounts: this.accounts.getAllAccounts().map((a) => a.toJSON()),
      transactions: this.history.getAllTransactions().map((t) => t.toJSON()),
    };
  }

  static fromJSON(data) {
    const bank = new Bank();
    for (const a of data.accounts || []) {
      // Rebuild without re-checking the opening-balance rule (balance may have changed)
      const Cls = a.type === "Savings Account" ? SavingsAccount : CurrentAccount;
      const acc = Object.create(Cls.prototype);
      acc._accountNumber = a.accountNumber;
      acc._holderName = a.holderName;
      acc._balance = a.balance;
      bank.accounts._accounts.set(a.accountNumber, acc);
    }
    for (const t of data.transactions || []) {
      bank.history._transactions.push(
        new Transaction(t.id, t.type, t.from, t.to, t.amount, t.status, t.dateTime));
    }
    bank.accounts._accountCounter = data.accountCounter || 1001;
    bank.history._counter = data.txnCounter || 1001;
    return bank;
  }
}

if (typeof module !== "undefined") {
  module.exports = { Account, SavingsAccount, CurrentAccount, Transaction, TransactionHistory,
    AccountService, TransactionValidator, BankingService, TransferService, Bank };
}

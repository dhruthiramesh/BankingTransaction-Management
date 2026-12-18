/* User interface for the web version. All banking rules live in bank.js. */
(function () {
  const STORAGE_KEY = "banking-system-v1";
  let bank = load();

  const $ = (sel) => document.querySelector(sel);
  const money = (n) => "Rs. " + n.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  // Same format as the Java version: dd-MM-yyyy HH:mm:ss
  const fmtDate = (iso) => {
    const d = new Date(iso);
    if (isNaN(d)) return "-";
    const p = (n) => String(n).padStart(2, "0");
    return `${p(d.getDate())}-${p(d.getMonth() + 1)}-${d.getFullYear()} ` +
      `${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`;
  };

  function load() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? Bank.fromJSON(JSON.parse(raw)) : new Bank();
    } catch (e) {
      return new Bank();
    }
  }

  function save() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(bank.toJSON())); } catch (e) { /* storage unavailable */ }
  }

  function el(tag, attrs, ...children) {
    const node = document.createElement(tag);
    for (const [k, v] of Object.entries(attrs || {})) {
      if (k === "class") node.className = v;
      else if (k.startsWith("on")) node.addEventListener(k.slice(2), v);
      else node.setAttribute(k, v);
    }
    for (const c of children) node.append(c);
    return node;
  }

  // Icon from the SVG sprite in index.html
  function icon(name) {
    const NS = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(NS, "svg");
    svg.setAttribute("aria-hidden", "true");
    const use = document.createElementNS(NS, "use");
    use.setAttribute("href", "#i-" + name);
    svg.append(use);
    return svg;
  }

  function showResult(ok, message) {
    const box = $("#result");
    box.hidden = false;
    box.className = "result " + (ok ? "ok" : "bad");
    box.replaceChildren(icon(ok ? "check" : "x"), el("span", {}, message));
  }

  // ---------- Tabs ----------
  document.querySelectorAll(".tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      document.querySelectorAll(".tab").forEach((t) => {
        t.classList.toggle("active", t === tab);
        t.setAttribute("aria-selected", t === tab);
      });
      document.querySelectorAll(".panel").forEach((p) =>
        p.classList.toggle("active", p.dataset.panel === tab.dataset.tab));
      $("#result").hidden = true;
    });
  });

  document.querySelectorAll('#panel-open input[name="type"]').forEach((r) =>
    r.addEventListener("change", () => {
      $("#openHint").textContent = r.value === "savings" && r.checked
        ? "Savings: minimum balance Rs. 1000 at all times."
        : "Current: overdraft allowed up to Rs. 5000.";
    }));

  // ---------- Forms ----------
  const amountOf = (form) => {
    const v = form.elements.amount.value.trim();
    return v === "" ? NaN : Number(v);
  };

  $("#panel-open").addEventListener("submit", (e) => {
    e.preventDefault();
    const f = e.target;
    const type = f.elements.type.value;
    try {
      const acc = type === "savings"
        ? bank.accounts.createSavingsAccount(f.elements.name.value, amountOf(f))
        : bank.accounts.createCurrentAccount(f.elements.name.value, amountOf(f));
      showResult(true, `${acc.getAccountType()} created. Account number: ${acc.getAccountNumber()} · Balance ${money(acc.getBalance())}`);
      f.reset();
      $("#openHint").textContent = "Savings: minimum balance Rs. 1000 at all times.";
      commit();
    } catch (err) {
      showResult(false, err.message);
    }
  });

  $("#panel-deposit").addEventListener("submit", (e) => {
    e.preventDefault();
    const f = e.target;
    const r = bank.banking.deposit(f.elements.account.value, amountOf(f));
    showResult(r.ok, r.ok ? `${r.message} ${r.transaction.getTransactionId()} · New balance ${money(r.account.getBalance())}` : r.message);
    if (r.ok) f.elements.amount.value = "";
    commit();
  });

  $("#panel-withdraw").addEventListener("submit", (e) => {
    e.preventDefault();
    const f = e.target;
    const r = bank.banking.withdraw(f.elements.account.value, amountOf(f));
    showResult(r.ok, r.ok ? `${r.message} ${r.transaction.getTransactionId()} · New balance ${money(r.account.getBalance())}` : r.message);
    if (r.ok) f.elements.amount.value = "";
    commit();
  });

  $("#panel-transfer").addEventListener("submit", (e) => {
    e.preventDefault();
    const f = e.target;
    const r = bank.transfers.transfer(f.elements.from.value, f.elements.to.value, amountOf(f));
    showResult(r.ok, r.ok
      ? `${r.message} ${r.transaction.getTransactionId()} · ${r.sender.getAccountNumber()}: ${money(r.sender.getBalance())} · ${r.receiver.getAccountNumber()}: ${money(r.receiver.getBalance())}`
      : r.message);
    if (r.ok) f.elements.amount.value = "";
    commit();
  });

  // ---------- Header actions ----------
  $("#resetAll").addEventListener("click", () => {
    if (!confirm("Delete all accounts and transactions stored in this browser?")) return;
    bank = new Bank();
    $("#result").hidden = true;
    $("#historyFilter").value = "";
    $("#historySearch").value = "";
    commit();
  });

  $("#loadDemo").addEventListener("click", () => {
    if (bank.accounts.getAllAccounts().length &&
        !confirm("Replace the current data with sample data?")) return;
    bank = new Bank();
    const a = bank.accounts.createSavingsAccount("Rahul Sharma", 5000);
    const b = bank.accounts.createCurrentAccount("Priya Nair", 3000);
    const c = bank.accounts.createSavingsAccount("Asha Rao", 12000);
    bank.banking.deposit(a.getAccountNumber(), 1000);
    bank.banking.withdraw(a.getAccountNumber(), 2000);
    bank.banking.withdraw(a.getAccountNumber(), 3500);
    bank.banking.withdraw(b.getAccountNumber(), 7000);
    bank.transfers.transfer(c.getAccountNumber(), b.getAccountNumber(), 2500);
    bank.transfers.transfer(a.getAccountNumber(), c.getAccountNumber(), 9000);
    showResult(true, "Sample data loaded: 3 accounts and 6 transactions.");
    $("#historyFilter").value = "";
    commit();
  });

  // Keep the transfer "to" account different from the "from" account when possible
  function pickDifferentReceiver() {
    const f = $("#panel-transfer").elements;
    if (f.to.value !== f.from.value || f.to.options.length < 2) return;
    const other = Array.from(f.to.options).find((o) => o.value !== f.from.value);
    if (other) f.to.value = other.value;
  }
  $("#panel-transfer").elements.from.addEventListener("change", pickDifferentReceiver);

  $("#historyFilter").addEventListener("change", () => { renderAccounts(); renderHistory(); });
  $("#historySearch").addEventListener("input", renderHistory);

  // ---------- Rendering ----------
  function commit() {
    save();
    render();
  }

  function render() {
    const accounts = bank.accounts.getAllAccounts();
    const txns = bank.history.getAllTransactions();

    $("#statAccounts").textContent = accounts.length;
    $("#statBalance").textContent = money(accounts.reduce((s, a) => s + a.getBalance(), 0));
    $("#statTxns").textContent = txns.length;
    $("#statSuccess").textContent = txns.filter((t) => t.isSuccessful()).length;
    $("#statFailed").textContent = txns.filter((t) => !t.isSuccessful()).length;

    // Account selects
    document.querySelectorAll(".account-select").forEach((sel, i) => {
      const prev = sel.value;
      sel.replaceChildren(...accounts.map((a) =>
        el("option", { value: a.getAccountNumber() },
          `${a.getAccountNumber()} - ${a.getHolderName()} (${money(a.getBalance())})`)));
      if (!accounts.length) sel.append(el("option", { value: "" }, "No accounts yet"));
      if (accounts.some((a) => a.getAccountNumber() === prev)) sel.value = prev;
    });
    pickDifferentReceiver();

    const filter = $("#historyFilter");
    const prevFilter = filter.value;
    filter.replaceChildren(el("option", { value: "" }, "All accounts"),
      ...accounts.map((a) => el("option", { value: a.getAccountNumber() },
        `${a.getAccountNumber()} - ${a.getHolderName()}`)));
    filter.value = accounts.some((a) => a.getAccountNumber() === prevFilter) ? prevFilter : "";

    renderAccounts();
    renderHistory();
  }

  // Account list, drawn as bank cards. Clicking a card filters the history to it.
  function renderAccounts() {
    const accounts = bank.accounts.getAllAccounts();
    const selected = $("#historyFilter").value;
    const list = $("#accountList");

    if (!accounts.length) {
      list.replaceChildren(el("div", { class: "empty-state" },
        icon("wallet"),
        el("b", {}, "No accounts yet"),
        el("p", {}, "Open an account, or click “Load sample data” to explore.")));
      return;
    }

    list.replaceChildren(...accounts.map((a) => {
      const isSavings = a instanceof SavingsAccount;
      const num = a.getAccountNumber();
      const bal = a.getBalance();
      const balanceLabel = el("small", {}, "Available balance");
      if (bal < 0) balanceLabel.append(el("span", { class: "acct-neg" }, "Overdraft"));

      return el("button", {
        type: "button",
        class: "acct " + (isSavings ? "savings" : "current") + (selected === num ? " selected" : ""),
        "aria-pressed": String(selected === num),
        "aria-label": `${a.getAccountType()} ${num}, ${a.getHolderName()}, balance ${money(bal)}. Show transactions.`,
        onclick: () => {
          const filter = $("#historyFilter");
          filter.value = filter.value === num ? "" : num;
          $("#historySearch").value = "";
          renderAccounts();
          renderHistory();
          if (filter.value) $("#histTitle").scrollIntoView({ behavior: "smooth", block: "start" });
        },
      },
        el("span", { class: "acct-type" }, a.getAccountType()),
        el("span", { class: "acct-chip" }, icon("chip")),
        el("span", { class: "acct-balance" }, balanceLabel, money(bal)),
        el("span", { class: "acct-name" }, a.getHolderName()),
        el("span", { class: "acct-number" }, num),
        el("span", { class: "acct-rule" },
          isSavings ? "Minimum balance Rs. 1,000" : "Overdraft limit Rs. 5,000"));
    }));
  }

  const TYPE_LABEL = { DEPOSIT: "Deposit", WITHDRAWAL: "Withdrawal", TRANSFER: "Transfer" };
  const TYPE_ICON = { DEPOSIT: "down", WITHDRAWAL: "up", TRANSFER: "swap" };

  // Sign of a transaction's amount: from the selected account's point of view,
  // or for the whole bank when no account is selected (transfers move money inside the bank)
  function amountSign(t, acc) {
    if (acc) return t.getToAccount() === acc ? "plus" : "minus";
    if (t.getTransactionType() === "DEPOSIT") return "plus";
    if (t.getTransactionType() === "WITHDRAWAL") return "minus";
    return "";
  }

  function renderHistory() {
    const acc = $("#historyFilter").value;
    const query = $("#historySearch").value.trim().toUpperCase();

    let rows = acc ? bank.history.getTransactionsForAccount(acc) : bank.history.getAllTransactions();
    if (query) rows = rows.filter((t) => t.getTransactionId().includes(query));
    rows = rows.slice().reverse(); // newest first

    const summary = $("#accountSummary");
    if (acc) {
      const s = bank.history.getAccountSummary(acc);
      const account = bank.accounts.findAccount(acc);
      summary.hidden = false;
      const tile = (label, value, cls) =>
        el("div", {}, el("span", {}, label), el("b", cls ? { class: cls } : {}, value));
      summary.replaceChildren(
        tile("Account", acc + " · " + account.getHolderName()),
        tile("Transactions", String(bank.history.getTransactionsForAccount(acc).length)),
        tile("Total credited", "+ " + money(s.credited), "plus"),
        tile("Total debited", "− " + money(s.debited), "minus"),
        tile("Balance", money(account.getBalance())));
    } else {
      summary.hidden = true;
    }

    const exact = query ? bank.history.findTransaction(query) : null;
    $("#historyBody").replaceChildren(...rows.map((t) => {
      const type = t.getTransactionType();
      const sign = amountSign(t, acc);
      const prefix = sign === "plus" ? "+ " : sign === "minus" ? "− " : "";
      const amountClass = "num " + (t.isSuccessful() ? sign : "failed");
      return el("tr", { class: exact === t ? "highlight" : "" },
        el("td", {}, el("div", { class: "txn" },
          el("span", { class: "txn-icon " + type }, icon(TYPE_ICON[type] || "list")),
          el("div", {}, el("b", {}, TYPE_LABEL[type] || type), el("small", {}, t.getTransactionId())))),
        el("td", { class: "mono" }, t.getFromAccount()),
        el("td", { class: "mono" }, t.getToAccount()),
        el("td", { class: amountClass }, prefix + money(t.getAmount())),
        el("td", {}, fmtDate(t.getDateTime())),
        el("td", {}, el("span", { class: "status " + t.getStatus() }, t.getStatus())));
    }));

    const empty = $("#historyEmpty");
    empty.hidden = rows.length > 0;
    empty.textContent = bank.history.getTransactionCount() === 0
      ? "No transactions recorded yet."
      : "No transactions match this filter.";
  }

  render();
})();

# BudgetWise — Plain-English Project Guide & Master Architecture

> **Project:** AI-Assisted Personal Finance & Budgeting Application  
> **Course:** UVT Object-Oriented Programming (2026) | Project 4  
> **Architecture:** Clean Student Model (16 Java Classes across 7 Packages)  
> **Technology:** Java 21 LTS, Apache Maven, JUnit 5  
> **Repository:** https://github.com/Omarbendhaou/budgetwise-app.git  

---

## 1. What is BudgetWise? (The Big Picture)

Imagine **BudgetWise** as a smart personal banking dashboard and financial copilot that runs on your desktop. It does what modern financial apps (like Revolut or Apple Card) do, but built in pure, clean Java with zero third-party framework bloat:

1. **Tracks Your Money:** Manages `CheckingAccount` (cash balance with zero-floor invariant) and `CreditAccount` (borrowed funds up to a strict credit limit).
2. **Atomic Inter-Account Transfers:** Moves funds safely between accounts (e.g. paying credit card debt from checking).
3. **Live Transaction Recording:** Allows users to record new income and expenses interactively with real-time domain invariant verification.
4. **The Observer Pattern Watchdog:** Emits real-time alerts whenever a purchase exceeds $150.00 or budget utilization reaches 80% (Warning) or 100% (Critical).
5. **High-Resolution Smooth Unicode Gauges:** Visualizes category spending with 20-character smooth geometric progress bars (`▰▰▰▰▰▰▰▰▰▰▰▰▰▰▰▰▰▱▱▱`).
6. **Pluggable Analytics (Strategy Pattern):** Swaps spending calculation algorithms dynamically at runtime between current calendar totals and 3-month rolling averages.
7. **Java 21 Streams & Lambdas:** Aggregates category spending using functional streams (`Collectors.groupingBy`) and produces official monthly bank statements.
8. **AI Savings Advisor & Financial Health Score:** Calculates required monthly pace to reach financial goals, recommends 25% cuts on top discretionary spending, and computes an overall 0–100 Financial Health Score.
9. **Domain Exception Hierarchy:** Enforces invariants with typed `BudgetWiseException(ErrorCode)` rather than generic runtime exceptions.
10. **CSV Data Persistence:** Automatically persists transactions to `data/transactions.csv` using modern Java I/O (`BufferedReader` / `PrintWriter`) with explicit UTF-8 encoding.

---

## 2. Package & Class Architecture (16 Classes)

```text
src/main/java/com/budgetwise/
 ├── exception/
 │    └── BudgetWiseException.java (Domain exception with typed ErrorCode enum)
 ├── model/
 │    ├── Category.java            (Enum: FOOD, HOUSING, TRANSPORTATION, ENTERTAINMENT, UTILITIES, OTHER)
 │    ├── Account.java             (Abstract base class: id, name, balance, deposit, transferTo)
 │    ├── CheckingAccount.java     (Cash account: prevents negative balance, throws INSUFFICIENT_FUNDS)
 │    ├── CreditAccount.java       (Credit card: allows debt up to creditLimit, throws CREDIT_LIMIT_EXCEEDED)
 │    ├── Transaction.java         (Immutable entity: implements Comparable<Transaction>, static Comparators)
 │    ├── Budget.java              (Monthly spending limits per category and percentage calculation)
 │    ├── FinancialGoal.java       (Savings target with deadline and monthly pace calculator)
 │    └── Alert.java               (Value object encapsulating message, severity, and rule source)
 ├── strategy/
 │    ├── SpendingStrategy.java    (Strategy Pattern interface defining calculateSpending contract)
 │    ├── MonthlyTotalStrategy.java(Sums expenses occurring within current calendar month)
 │    └── RollingAverageStrategy.java (Calculates 3-month moving average of category spending)
 ├── rule/
 │    ├── SpendingRule.java        (Rule engine interface: evaluate transaction against budget state)
 │    ├── AlertListener.java       (Observer interface for real-time alert notifications)
 │    ├── BudgetThresholdRule.java (Fires WARNING at >= 80% and CRITICAL at >= 100% of budget)
 │    └── LargePurchaseRule.java   (Fires WARNING if a single purchase exceeds $150.00)
 ├── service/
 │    ├── SpendingAnalyzer.java    (Controller orchestrating strategies, rules, and observer notifications)
 │    └── SavingsAdvisor.java      (AI decision engine: goal pacing, discretionary cuts & 0-100 Health Score)
 ├── storage/
 │    └── CsvStorage.java          (CSV persistence using BufferedReader/PrintWriter with UTF-8)
 └── ui/
      └── Main.java                (11-option console CLI, live transaction entry & 3-scenario demo)
```

---

## 3. Team Responsibilities & Ownership (4 Members)

| Member | Assigned Git Branch | Classes Owned & Main Responsibilities | Core OOP Concept to Defend |
| :--- | :--- | :--- | :--- |
| **Member 1<br/>(Ahmed)** | `feature/domain-and-storage` | • `Account.java`<br>• `CheckingAccount.java`<br>• `CreditAccount.java`<br>• `Transaction.java`<br>• `Category.java` | **Inheritance, Polymorphism & Collections:**<br>Abstract base `Account` overridden by `CheckingAccount` and `CreditAccount`. `Account.transferTo()` atomic messaging. `Comparable` natural sorting vs `Comparator` custom ordering. |
| **Member 2** | `feature/analytics-and-strategy` | • `Budget.java`<br>• `SpendingStrategy.java`<br>• `MonthlyTotalStrategy.java`<br>• `RollingAverageStrategy.java`<br>• `SpendingAnalyzer.java` | **Strategy Pattern & Open/Closed Principle:**<br>Decoupling spending analytics algorithms so new strategies can be plugged in at runtime without modifying `SpendingAnalyzer`. Java 21 Streams breakdown. |
| **Member 3** | `feature/rules-and-advisor` | • `SpendingRule.java`<br>• `AlertListener.java`<br>• `BudgetThresholdRule.java`<br>• `LargePurchaseRule.java`<br>• `SavingsAdvisor.java`<br>• `FinancialGoal.java`<br>• `Alert.java` | **Observer Pattern & Decision Support:**<br>`AlertListener` decoupled observer for real-time event notifications. Rule engine evaluating threshold rules. AI goal pace calculation and 0–100 Financial Health Score. |
| **Member 4<br/>(Omar - Lead)** | `main` (Integrator) | • `BudgetWiseException.java`<br>• `CsvStorage.java`<br>• `Main.java`<br>• `pom.xml`<br>• Integration Architecture & Live Defense Demo | **System Integration, Exceptions & Persistence:**<br>Custom domain exception hierarchy with `ErrorCode` enum. UTF-8 CSV persistence. Interactive 11-option CLI, clean slate startup, and automated 3-scenario defense demo. |

---

## 4. The 11-Option Interactive Menu Walkthrough

When launching `Main.java` in Apache NetBeans, the user enters an interactive console:

```text
--- MAIN MENU ---
1. View Accounts & Transfer Funds
2. Record New Transaction (Expense / Income) [Live Real-Time]
3. View Transactions (Filter by Category / Sort by Date & Amount)
4. View Category Budgets (With Progress Bars & Health Score)
5. Run Spending Anomaly & Alert Watchdog (Observer Pattern)
6. View Official Monthly Statement & Stream Breakdown (File Export)
7. View Financial Goals & AI Savings Recommendations
8. Simulate Purchase ("What-If" AI Decision Sandbox)
9. Clear All Transactions (Start Fresh Clean Slate)
10. Load Sample Starter Transactions (Optional)
11. Run Automated 3-Scenario Defense Demo (Backup)
12. Exit Application
```

### Key Workflow Highlights:
- **Clean Slate Startup:** Starts with 0 transactions so all category budgets begin at 0% and the Financial Health Score starts at 100/100 [EXCELLENT].
- **Option 2 (Live Entry):** Prompts for account, expense/income, category, description, and amount. Catches `BudgetWiseException` if checking overdrafts, saves to `transactions.csv`, and triggers live **Observer Pattern** alerts on screen!
- **Option 3 (Stream Filtering & Sorting):** Allows dynamic filtering by All, Category (`FOOD`, `ENTERTAINMENT`, etc.), Expenses Only, or Income Only using Java 21 Streams (`.filter(...)`), followed by sorting via `Comparable` (Date) or `Comparator` (Amount).
- **Option 4 (Solid Fintech Gauges):** Renders high-resolution 20-character bars (`[█████████████████░░░]`) with clean currency formatting (`$330.50 / $400.00`).
- **Option 6 (Official Statement & File Export):** Renders the monthly statement with stream category breakdown and provides a 1-click option to export directly to `data/statement_YYYY-MM.txt` using UTF-8 `PrintWriter`.
- **Option 8 ("What-If" AI Spending Simulator):** Simulates a prospective purchase without spending real money. Calculates projected category utilization, Financial Health Score drops, savings goal delays, and provides an actionable recommendation (`RECONSIDER OR DELAY`, `PROCEED WITH CAUTION`, or `APPROVED`).
- **Option 9 & 10 (Reset & Presets):** Reset back to 0 in 1 second, or load sample starter data instantly.
- **Option 11 (Automated Demo):** Runs all 3 complex defense scenarios in 10 seconds as a backup for oral defense.

---

## 5. Automated JUnit 5 Test Suite (17 Tests)

Run with <kbd>Alt</kbd> + <kbd>F6</kbd> in Apache NetBeans:

1. **`AccountTest.java` (7 tests):**
   - Deposits and valid withdrawals.
   - JUnit 5 Parameterized deposits (`@ParameterizedTest` with `@ValueSource`).
   - Checking zero-overdraft invariant (`BudgetWiseException(INSUFFICIENT_FUNDS)`).
   - Credit card limit enforcement (`BudgetWiseException(CREDIT_LIMIT_EXCEEDED)`).
   - Inter-account atomic transfer success.
   - Inter-account transfer insufficient funds rollback.
   - `Comparable` (newest first) vs `Comparator` (highest amount first).
2. **`StrategyTest.java` (2 tests):**
   - `MonthlyTotalStrategy` filters transactions outside target month and ignores income.
   - `RollingAverageStrategy` computes 3-month moving average.
3. **`SpendingRuleTest.java` (4 tests):**
   - `BudgetThresholdRule` triggers `WARNING` at 80% and `CRITICAL` at 100%.
   - `LargePurchaseRule` flags expenses > $150.00.
   - `AlertListener` Observer pattern notification verification.
   - Java 21 Streams category aggregation and bank statement generator.
4. **`SavingsAdvisorTest.java` (3 tests):**
   - Goal pace calculation ($200/mo) and discretionary spending cut advice.
   - Financial Health Score computation (100 - penalties).
   - The "What-If" purchase simulator verifying projected budget breaches and recommendations.
5. **`CsvStorageTest.java` (1 test):**
   - Round-trip file persistence test verifying UTF-8 encoding, dates, and amounts.

---

## 6. Oral Defense Strategy (Top Q&A by Member)

### Member 1 (Ahmed - Domain & Accounts):
- **Q: Why is `Account` an abstract class?**  
  *A:* "In real banking, a generic account does not exist. Checking and Credit cards have completely opposite withdrawal rules. `Account` defines common state and abstract contracts, while subclasses enforce specific invariants."
- **Q: How does `transferTo()` work?**  
  *A:* "It atomically checks `canWithdraw()`, debits the source account, and credits the target account. If funds are insufficient, no money moves and the method returns false."

### Member 2 (Strategy & Analytics):
- **Q: Why use the Strategy Pattern for spending analysis?**  
  *A:* "To satisfy the Open/Closed Principle. Users want both monthly totals and 3-month rolling averages. We can swap algorithms dynamically via `analyzer.setStrategy(...)` without modifying `SpendingAnalyzer`."

### Member 3 (Rules & AI Advisor):
- **Q: How does the Observer Pattern work in BudgetWise?**  
  *A:* "We created the `AlertListener` functional interface. When a new transaction is recorded or analyzed, `SpendingAnalyzer` evaluates active rules and invokes `onAlertTriggered()` on all registered listeners, completely decoupling detection from presentation."

### Member 4 (Omar - Architecture & Persistence):
- **Q: Why create custom `BudgetWiseException`?**  
  *A:* "It provides typed `ErrorCode` enums (`INSUFFICIENT_FUNDS`, `CREDIT_LIMIT_EXCEEDED`, etc.) instead of generic runtime exceptions. This allows the UI to catch specific domain errors and display user-friendly recovery messages."
- **Q: Why use `StandardCharsets.UTF_8` in `CsvStorage`?**  
  *A:* "Platform-default file readers cause encoding corruption between Windows, Mac, and Linux. Explicit UTF-8 ensures reliable cross-platform data persistence."

# BudgetWise — Plain-English Project Guide

> **Project:** AI-Assisted Personal Finance and Budgeting Application  
> **Course:** UVT Object-Oriented Programming (2026)  
> **Architecture:** Clean Student Model (15 Classes)  
> **Technology:** Java 21 LTS, Apache Maven, JUnit 5  

---

## 1. What is BudgetWise? (The Big Picture)

Imagine **BudgetWise** as a smart personal banking dashboard and financial copilot that lives on your computer. It does what modern financial apps (like Revolut or Apple Card) do, but built in clean, pure Java:
1. **Tracks Your Money:** Manages checking accounts (cash) and credit accounts (borrowed money).
2. **Atomic Fund Transfers:** Allows moving money between accounts (e.g. paying credit card debt from checking).
3. **Watches Your Spending:** Categorizes every purchase (Food, Housing, Entertainment, etc.) and keeps you within monthly budgets.
4. **Acts as a Watchdog:** Alerts you immediately if you exceed 80% or 100% of a budget, or if a single purchase is abnormally high (> $150).
5. **Calculates Financial Health & Savings Pace:** Evaluates overall financial discipline (0-100 score), calculates pace toward financial goals (like saving $1,200 for a laptop), and suggests realistic monthly cuts on discretionary spending.
6. **Robust Error Handling:** Employs domain-specific exceptions (`BudgetWiseException`) with structured error codes.
7. **Saves Your Data:** Stores all accounts and transactions into human-readable CSV files so your data persists between sessions.

---

## 2. The 4 Pillars & 15 Java Classes

The codebase is organized into clean, focused packages:

```
src/main/java/com/budgetwise/
 ├── exception/
 │    └── BudgetWiseException.java (Domain exception with ErrorCode enum)
 ├── model/
 │    ├── Category.java            (Enum: FOOD, HOUSING, TRANSPORT, ENTERTAINMENT, UTILITIES, OTHER)
 │    ├── Account.java             (Abstract base class: id, name, balance, deposit, transferTo)
 │    ├── CheckingAccount.java     (Cash account: prevents negative balance)
 │    ├── CreditAccount.java       (Credit card: enforces credit limit)
 │    ├── Transaction.java         (Immutable entity: implements Comparable<Transaction>, Comparators)
 │    ├── Budget.java              (Monthly spending limits per category)
 │    ├── FinancialGoal.java       (Savings target with target date)
 │    └── Alert.java               (Warning or critical notification)
 ├── strategy/
 │    ├── SpendingStrategy.java    (Interface: defines calculateSpending contract)
 │    ├── MonthlyTotalStrategy.java(Sums spending within current calendar month)
 │    └── RollingAverageStrategy.java (Calculates 3-month rolling average)
 ├── rule/
 │    ├── SpendingRule.java        (Interface: evaluate transaction against state)
 │    ├── BudgetThresholdRule.java (Fires WARNING at 80% and CRITICAL at 100% of budget)
 │    └── LargePurchaseRule.java   (Fires WARNING if a single purchase > $150.00)
 ├── service/
 │    ├── SpendingAnalyzer.java    (Uses SpendingStrategy to summarize category trends)
 │    └── SavingsAdvisor.java      (Calculates required monthly savings & Financial Health Score)
 ├── storage/
 │    └── CsvStorage.java          (Saves and loads accounts and transactions via CSV)
 └── ui/
      └── Main.java                (Console CLI with progress bars, sorting, & 3 live demo scenarios)
```

---

## 3. How the Core Features Work (In Simple Terms)

### A. Checking vs. Credit Accounts & Inter-Account Transfers
- **`Account` (Abstract):** Contains common logic (account ID, owner name, balance). It declares abstract methods: `canWithdraw(...)` and `withdraw(...)`.
- **`CheckingAccount`:** Overrides `withdraw()`. It enforces the rule: `balance - amount >= 0`. If you try to spend more than you have, it throws `BudgetWiseException(INSUFFICIENT_FUNDS)`.
- **`CreditAccount`:** Overrides `withdraw()`. It allows spending into the negative up to a `creditLimit`. Balance represents debt. If your limit is $1,000 and balance is $900, attempting a $150 charge throws `BudgetWiseException(CREDIT_LIMIT_EXCEEDED)`.
- **`transferTo(...)`:** Method in `Account.java` that coordinates an atomic transfer from one account to another (e.g. paying credit card balance from checking).

### B. Comparable vs. Comparator in `Transaction`
- **Natural Order (`Comparable<Transaction>`):** Default sorting order places newest transactions first.
- **Custom Order (`Comparator<Transaction>`):** Static comparators like `Transaction.BY_AMOUNT_DESC` allow sorting transactions from highest to lowest amount without altering the class.

### C. The Strategy Pattern (Flexible Analytics)
Users want to see spending trends in different ways:
- **`MonthlyTotalStrategy`:** Sums spending in the current month.
- **`RollingAverageStrategy`:** Averages the past 3 months to see long-term habits.
Instead of messy `if/else` statements, `SpendingAnalyzer` accepts any class implementing `SpendingStrategy`. You can switch strategies at runtime:
```java
analyzer.setStrategy(new RollingAverageStrategy(3));
```

### D. The Watchdog Rule Engine
Every time a purchase occurs, it is evaluated by active rules:
1. `BudgetThresholdRule`: Checks category budget utilization.
   - **80% - 100%:** Generates a `WARNING` alert.
   - **Over 100%:** Generates a `CRITICAL` alert.
2. `LargePurchaseRule`: Generates a `WARNING` if an expense exceeds $150.00.

### E. AI Savings Advisor & Financial Health Score
- **Goal Pacing:** Computes monthly savings target: $\frac{\$1,200}{6} = \$200\text{/month}$.
- **Discretionary Spending Cuts:** Identifies high-cost discretionary categories (Food, Entertainment) and recommends actionable cuts.
- **Financial Health Score:** Calculates an overall 0–100 score based on budget discipline, displayed with graphical progress bars: `[==========] 100%`.

---

## 4. The 3 Automated Demonstration Scenarios

When you run `Main.java` (or choose Option 6), it demonstrates three realistic scenarios:

- **Scenario 1: Safe Spending, Cash Floor Invariant & Inter-Account Transfer**  
  Deposits $500 into Checking. Rejects a $2000 overdraft with `INSUFFICIENT_FUNDS`. Transfers $200 from Checking to Credit card.
- **Scenario 2: Excessive Credit Spending & Alert Watchdog**  
  Charges a $240 luxury dinner. The rule engine triggers:
  1. `[WARNING]` Large purchase detected ($240 > $150 threshold).
  2. `[CRITICAL]` Budget exceeded (Food budget at 111.7% utilization).
- **Scenario 3: Strategy Swapping, Transaction Sorting & AI Coaching**  
  Switches analyzer from Calendar Total ($335.00) to 3-Month Rolling Average ($111.67/mo). Demonstrates transaction sorting via `Comparable` (newest first) and `Comparator` (highest amount first). AI Advisor recommends cutting Food by $83.75/month and reports a Financial Health Score of **75/100**.

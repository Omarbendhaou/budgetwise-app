# BudgetWise — AI-Assisted Personal Finance & Budgeting Application

> **Institution:** Virtual University of Tunis (UVT) — Object-Oriented Programming (2026)  
> **Technology Stack:** Java 21 LTS, Apache Maven, JUnit 5, Java Swing  
> **Codebase:** 21 Classes across 7 Packages | **Tests:** 20/20 JUnit 5 Test Runs Passing  

---

## Project Team

| Member | Name | Assigned Packages & Responsibilities |
| :--- | :--- | :--- |
| **Member 1** | **Ahmed Rejeb** | `com.budgetwise.model` — Domain entities (`Account`, `CheckingAccount`, `CreditAccount`, `Transaction`, `Category`, `Budget`, `FinancialGoal`, `Alert`), financial invariants, and dual sorting (`Comparable` & `Comparator`) |
| **Member 2** | **Rym Hizem** | `com.budgetwise.rule` — Anomaly detection rules (`SpendingRule`, `BudgetThresholdRule`, `LargePurchaseRule`) and Observer pattern (`AlertListener`) |
| **Member 3** | **Lina Mahouachi** | `com.budgetwise.strategy` & `com.budgetwise.service` — Pluggable strategies (`SpendingStrategy`, `MonthlyTotalStrategy`, `RollingAverageStrategy`), `SpendingAnalyzer`, and `SavingsAdvisor` |
| **Member 4** | **Mohamed Omar Ben Dhaou** | `com.budgetwise.storage`, `com.budgetwise.exception`, `com.budgetwise.ui` — `CsvStorage` persistence, `BudgetWiseException`, interactive CLI (`Main`), and Swing GUI (`BudgetWiseGUI`) |

---

## Submission Structure

```text
BudgetWise_Project_Submission/
├── README.md                                  # Build, run, and test instructions
├── pom.xml                                    # Maven configuration (Java 21 + JUnit 5)
├── data/
│   └── transactions.csv                       # Sample CSV transaction ledger
├── report/
│   ├── BudgetWise_Final_Project_Report.pdf    # Final technical report (13 pages)
│   ├── BudgetWise_Final_Project_Report.tex    # LaTeX source
│   └── images/                                # High-resolution figures & screenshots
├── uml/
│   └── BudgetWise_UML_Class_Diagram.png       # UML class diagram
└── src/
    ├── main/java/com/budgetwise/              # 21-class modular Java 21 source
    └── test/java/com/budgetwise/              # 5 JUnit 5 test classes (20 test runs)
```

---

## How to Build, Test, and Run

### 1. Run Automated JUnit 5 Tests (Maven)
```bash
mvn test
```
Expected result: `Tests run: 20, Failures: 0, Errors: 0, Skipped: 0`.

### 2. Run the Swing Graphical Interface (GUI)
```bash
mvn compile exec:java -Dexec.mainClass="com.budgetwise.ui.BudgetWiseGUI"
```

### 3. Run the Interactive Console Interface (CLI + 3 Mandatory Scenarios)
```bash
mvn compile exec:java -Dexec.mainClass="com.budgetwise.ui.Main"
```
*(In Apache NetBeans IDE: **File → Open Project...** on this folder, then **Clean and Build**, **Test**, or **Run**.)*

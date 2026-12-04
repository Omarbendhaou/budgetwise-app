package com.budgetwise.ui;

import com.budgetwise.exception.BudgetWiseException;
import com.budgetwise.model.*;
import com.budgetwise.service.SavingsAdvisor;
import com.budgetwise.service.SpendingAnalyzer;
import com.budgetwise.storage.CsvStorage;
import com.budgetwise.strategy.MonthlyTotalStrategy;
import com.budgetwise.strategy.RollingAverageStrategy;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Main application entrypoint providing an interactive console CLI
 * and automated 3-scenario defense demonstrations.
 */
public class Main {
    private static final File CSV_FILE = new File("data/transactions.csv");

    public static void main(String[] args) {
        // Enforce UTF-8 on System.out so NetBeans displays real blocks instead of question marks
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
        } catch (Exception ignored) {}

        if (args.length > 0 && "demo".equalsIgnoreCase(args[0])) {
            runAutomatedDemonstrations();
            return;
        }

        // Initialize application state
        List<Account> accounts = new ArrayList<>();
        accounts.add(new CheckingAccount("CHK-101", "Primary Checking", new BigDecimal("1500.00")));
        accounts.add(new CreditAccount("CRD-202", "Rewards Credit Card", new BigDecimal("0.00"), new BigDecimal("2000.00")));

        YearMonth currentMonth = YearMonth.of(2026, 11);
        List<Budget> budgets = new ArrayList<>();
        budgets.add(new Budget(Category.FOOD, currentMonth, new BigDecimal("400.00")));
        budgets.add(new Budget(Category.ENTERTAINMENT, currentMonth, new BigDecimal("150.00")));
        budgets.add(new Budget(Category.TRANSPORTATION, currentMonth, new BigDecimal("200.00")));

        FinancialGoal goal = new FinancialGoal("Emergency Fund", new BigDecimal("3000.00"), new BigDecimal("1200.00"), YearMonth.of(2027, 4));

        List<Transaction> transactions = new ArrayList<>();
        try {
            if (CSV_FILE.exists()) {
                transactions = CsvStorage.loadTransactions(CSV_FILE);
            }
        } catch (Exception ignored) {}

        SpendingAnalyzer analyzer = new SpendingAnalyzer(new MonthlyTotalStrategy());
        // Register Observer Pattern alert listener
        analyzer.addAlertListener(alert ->
                System.out.println("  >>> [LIVE OBSERVER ALERT] " + alert.getSeverity() + ": " + alert.getMessage()));

        SavingsAdvisor advisor = new SavingsAdvisor();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=============================================================");
        System.out.println("  BudgetWise — AI-Assisted Personal Finance & Budgeting");
        System.out.println("  UVT Object-Oriented Programming 2026 | Project 4");
        System.out.println("=============================================================");
        if (transactions.isEmpty()) {
            System.out.println("  [STATUS] Clean session started (0 transactions recorded).");
            System.out.println("  Use Option 2 to insert transactions live and watch real-time updates!");
        } else {
            System.out.println("  [STATUS] Loaded " + transactions.size() + " transaction(s) from " + CSV_FILE.getPath());
        }

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. View Accounts & Transfer Funds");
            System.out.println("2. Record New Transaction (Expense / Income) [Live Real-Time]");
            System.out.println("3. View Transactions (Filter by Category / Sort by Date & Amount)");
            System.out.println("4. View Category Budgets (With Progress Bars & Health Score)");
            System.out.println("5. Run Spending Anomaly & Alert Watchdog (Observer Pattern)");
            System.out.println("6. View Official Monthly Statement & Stream Breakdown (File Export)");
            System.out.println("7. View Financial Goals & AI Savings Recommendations");
            System.out.println("8. Simulate Purchase (\"What-If\" AI Decision Sandbox)");
            System.out.println("9. Clear All Transactions (Start Fresh Clean Slate)");
            System.out.println("10. Load Sample Starter Transactions (Optional)");
            System.out.println("11. Run Automated 3-Scenario Defense Demo (Backup)");
            System.out.println("12. Exit Application");
            System.out.print("Select an option (1-12): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": {
                    System.out.println("\n[ACCOUNTS]");
                    for (int i = 0; i < accounts.size(); i++) {
                        System.out.printf("  [%d] %s%n", (i + 1), accounts.get(i));
                    }
                    System.out.print("\nPerform inter-account transfer? (y/n): ");
                    if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                        try {
                            System.out.print("Transfer amount ($): ");
                            BigDecimal transferAmt = new BigDecimal(scanner.nextLine().trim());
                            Account source = accounts.get(0);
                            Account target = accounts.get(1);
                            boolean ok = source.transferTo(target, transferAmt, "Card Payment Transfer");
                            if (ok) {
                                System.out.printf("Transfer successful! New balances:%n  %s%n  %s%n", source, target);
                            } else {
                                System.out.println("Transfer rejected: Insufficient funds in source account.");
                            }
                        } catch (BudgetWiseException e) {
                            System.out.println("Transfer error: " + e.getMessage());
                        } catch (Exception e) {
                            System.out.println("Invalid input: " + e.getMessage());
                        }
                    }
                    break;
                }

                case "2": {
                    System.out.println("\n[RECORD NEW TRANSACTION]");
                    System.out.println("Select Account:");
                    for (int i = 0; i < accounts.size(); i++) {
                        System.out.printf("  [%d] %s%n", (i + 1), accounts.get(i));
                    }
                    System.out.print("Choose account (1-" + accounts.size() + "): ");
                    int accIdx;
                    try {
                        accIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                        if (accIdx < 0 || accIdx >= accounts.size()) {
                            System.out.println("Invalid account choice.");
                            break;
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid number.");
                        break;
                    }
                    Account chosenAccount = accounts.get(accIdx);

                    System.out.println("Transaction Type: (1) Expense  (2) Income");
                    System.out.print("Choose type (1-2): ");
                    String typeChoice = scanner.nextLine().trim();
                    Transaction.Type txType = "2".equals(typeChoice) ? Transaction.Type.INCOME : Transaction.Type.EXPENSE;

                    Category chosenCategory = Category.OTHER;
                    if (txType == Transaction.Type.EXPENSE) {
                        System.out.println("Select Category:");
                        Category[] cats = Category.values();
                        for (int i = 0; i < cats.length; i++) {
                            System.out.printf("  [%d] %s%n", (i + 1), cats[i]);
                        }
                        System.out.print("Choose category (1-" + cats.length + "): ");
                        try {
                            int catIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                            if (catIdx >= 0 && catIdx < cats.length) {
                                chosenCategory = cats[catIdx];
                            }
                        } catch (Exception ignored) {}
                    }

                    System.out.print("Description: ");
                    String desc = scanner.nextLine().trim();
                    if (desc.isEmpty()) desc = (txType == Transaction.Type.INCOME ? "Income" : "Expense");

                    System.out.print("Amount ($): ");
                    BigDecimal txAmount;
                    try {
                        txAmount = new BigDecimal(scanner.nextLine().trim());
                        if (txAmount.compareTo(BigDecimal.ZERO) <= 0) {
                            System.out.println("Amount must be greater than zero.");
                            break;
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid amount format.");
                        break;
                    }

                    // Enforce domain account invariants
                    try {
                        if (txType == Transaction.Type.EXPENSE) {
                            chosenAccount.withdraw(txAmount);
                        } else {
                            chosenAccount.deposit(txAmount);
                        }
                    } catch (BudgetWiseException e) {
                        System.out.println("\n[TRANSACTION REJECTED] " + e.getMessage() + " (Error Code: " + e.getErrorCode() + ")");
                        break;
                    } catch (Exception e) {
                        System.out.println("\n[TRANSACTION REJECTED] " + e.getMessage());
                        break;
                    }

                    String txId = "TX-" + String.format("%03d", transactions.size() + 1);
                    Transaction newTx = new Transaction(txId, chosenAccount.getId(), LocalDate.now(), desc, txAmount, txType, chosenCategory);
                    transactions.add(newTx);

                    try {
                        CsvStorage.saveTransactions(CSV_FILE, transactions);
                    } catch (Exception e) {
                        System.out.println("Warning: could not persist to CSV: " + e.getMessage());
                    }

                    System.out.printf("%n  ✓ Success! %s recorded: %s ($%.2f)%n", txType, desc, txAmount);
                    System.out.printf("  ✓ Updated balance for %s: $%.2f%n", chosenAccount.getName(), chosenAccount.getBalance());

                    // Live Observer pattern evaluation!
                    if (txType == Transaction.Type.EXPENSE) {
                        List<Alert> liveAlerts = analyzer.evaluateTransaction(newTx, transactions, budgets);
                        if (liveAlerts.isEmpty()) {
                            System.out.println("  ✓ Spending within safe budget limits (no alerts triggered).");
                        }
                    }
                    break;
                }

                case "3": {
                    System.out.println("\n[TRANSACTIONS]");
                    if (transactions.isEmpty()) {
                        System.out.println("  No transactions recorded yet. Use Option 2 to record a transaction!");
                        break;
                    }

                    System.out.println("Filter by: (1) All  (2) Specific Category  (3) Expenses Only  (4) Income Only");
                    System.out.print("Select filter (1-4, default=1): ");
                    String filterOpt = scanner.nextLine().trim();

                    List<Transaction> displayList = new ArrayList<>(transactions);
                    String filterDesc = "All Transactions";

                    if ("2".equals(filterOpt)) {
                        System.out.println("Select Category to filter:");
                        Category[] cats = Category.values();
                        for (int i = 0; i < cats.length; i++) {
                            System.out.printf("  [%d] %s%n", (i + 1), cats[i]);
                        }
                        System.out.print("Choose category (1-" + cats.length + "): ");
                        try {
                            int catIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                            if (catIdx >= 0 && catIdx < cats.length) {
                                Category chosenCat = cats[catIdx];
                                displayList = displayList.stream()
                                        .filter(tx -> tx.getCategory() == chosenCat)
                                        .toList();
                                filterDesc = "Category: " + chosenCat;
                            }
                        } catch (Exception ignored) {}
                    } else if ("3".equals(filterOpt)) {
                        displayList = displayList.stream()
                                .filter(tx -> tx.getType() == Transaction.Type.EXPENSE)
                                .toList();
                        filterDesc = "Expenses Only";
                    } else if ("4".equals(filterOpt)) {
                        displayList = displayList.stream()
                                .filter(tx -> tx.getType() == Transaction.Type.INCOME)
                                .toList();
                        filterDesc = "Income Only";
                    }

                    if (displayList.isEmpty()) {
                        System.out.println("  No transactions matching filter [" + filterDesc + "].");
                        break;
                    }

                    System.out.print("Sort by: (1) Date Newest (Comparable)  (2) Highest Amount (Comparator) [default=1]: ");
                    String sortOpt = scanner.nextLine().trim();
                    List<Transaction> sortedList = new ArrayList<>(displayList);
                    if ("2".equals(sortOpt)) {
                        sortedList.sort(Transaction.BY_AMOUNT_DESC);
                        System.out.println("--- " + filterDesc + " (Sorted by Highest Amount First - Comparator) ---");
                    } else {
                        Collections.sort(sortedList); // Uses Transaction.compareTo
                        System.out.println("--- " + filterDesc + " (Sorted by Date Newest First - Comparable) ---");
                    }
                    for (Transaction tx : sortedList) {
                        System.out.println("  " + tx);
                    }
                    System.out.println("  Total matching: " + sortedList.size() + " transaction(s)");
                    break;
                }

                case "4":
                    System.out.println("\n[MONTHLY BUDGET STATUS: " + currentMonth + "]");
                    for (Budget b : budgets) {
                        BigDecimal spent = analyzer.calculateSpending(currentMonth, b.getCategory(), transactions);
                        double pct = b.calculateUsagePercentage(spent);
                        String badge = pct >= 100.0 ? "[CRITICAL EXCEEDED]" : (pct >= 80.0 ? "[WARNING]" : "[NORMAL]");
                        String bar = renderProgressBar(spent, b.getLimit(), 20);
                        String spentStr = "$" + String.format("%.2f", spent);
                        String limitStr = "$" + String.format("%.2f", b.getLimit());
                        System.out.printf("  %-15s %s  %9s / %-9s (%5.1f%%)  %s%n",
                                b.getCategory(), bar, spentStr, limitStr, pct, badge);
                    }
                    int healthScore = advisor.calculateFinancialHealthScore(budgets, transactions, currentMonth);
                    System.out.printf("%n  Financial Health Score: %d/100 [%s]%n",
                            healthScore, advisor.getHealthRating(healthScore));
                    break;

                case "5":
                    System.out.println("\n[SPENDING ANOMALY & ALERT WATCHDOG]");
                    List<Alert> alerts = analyzer.runAnalysis(currentMonth, transactions, budgets);
                    if (alerts.isEmpty()) {
                        System.out.println("  No anomalies detected. All spending within safe thresholds.");
                    } else {
                        System.out.println("  Active Anomaly Alerts:");
                        for (Alert a : alerts) {
                            System.out.println("    " + a);
                        }
                    }
                    break;

                case "6": {
                    System.out.println();
                    Account primaryAcc = accounts.isEmpty() ? null : accounts.get(0);
                    String statementText = analyzer.generateMonthlyStatement(currentMonth, primaryAcc, transactions, budgets);
                    System.out.print(statementText);
                    System.out.println("Category Spending Breakdown (Java 21 Streams):");
                    StringBuilder breakdownText = new StringBuilder();
                    breakdownText.append("\nCategory Spending Breakdown (Java 21 Streams):\n");
                    analyzer.getCategorySpendingBreakdown(currentMonth, transactions).forEach((cat, amt) -> {
                        String line = String.format("  • %-16s: $%.2f%n", cat, amt);
                        System.out.print(line);
                        breakdownText.append(line);
                    });

                    System.out.print("\nExport official statement to disk? (y/n): ");
                    if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                        File statementFile = new File("data/statement_" + currentMonth + ".txt");
                        try {
                            File parent = statementFile.getParentFile();
                            if (parent != null && !parent.exists()) parent.mkdirs();
                            try (PrintWriter pw = new PrintWriter(new FileWriter(statementFile, StandardCharsets.UTF_8))) {
                                pw.print(statementText);
                                pw.println(breakdownText.toString());
                            }
                            System.out.println("  ✓ Statement successfully exported to: " + statementFile.getPath());
                        } catch (Exception e) {
                            System.out.println("  Error exporting statement: " + e.getMessage());
                        }
                    }
                    break;
                }

                case "7":
                    System.out.println("\n[AI SAVINGS ADVISOR]");
                    List<String> advice = advisor.generateAdvice(goal, currentMonth, transactions);
                    for (String tip : advice) {
                        System.out.println("  • " + tip);
                    }
                    break;

                case "8": {
                    System.out.println("\n--- SIMULATE PURCHASE (\"WHAT-IF\" AI DECISION SANDBOX) ---");
                    System.out.println("Note: This simulates the purchase impact WITHOUT deducting real money.");
                    System.out.println("\nSelect Category to Simulate:");
                    Category[] cats = Category.values();
                    for (int i = 0; i < cats.length; i++) {
                        System.out.printf("  [%d] %s%n", (i + 1), cats[i]);
                    }
                    System.out.print("Choose category (1-" + cats.length + "): ");
                    Category simCat = Category.OTHER;
                    try {
                        int cIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                        if (cIdx >= 0 && cIdx < cats.length) {
                            simCat = cats[cIdx];
                        }
                    } catch (Exception ignored) {}

                    System.out.print("Proposed Purchase Amount ($): ");
                    BigDecimal simAmount;
                    try {
                        simAmount = new BigDecimal(scanner.nextLine().trim());
                        if (simAmount.compareTo(BigDecimal.ZERO) <= 0) {
                            System.out.println("Proposed amount must be greater than zero.");
                            break;
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid amount format.");
                        break;
                    }

                    String simReport = advisor.simulatePurchaseImpact(simCat, simAmount, budgets, transactions, currentMonth, goal);
                    System.out.print(simReport);
                    break;
                }

                case "9":
                    System.out.print("Clear all transactions and start fresh? (y/n): ");
                    if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                        transactions.clear();
                        try {
                            CsvStorage.saveTransactions(CSV_FILE, transactions);
                        } catch (Exception ignored) {}
                        System.out.println("All transactions cleared. Fresh clean slate ready!");
                    }
                    break;

                case "10":
                    transactions.clear();
                    transactions.add(new Transaction("TX-001", "CHK-101", LocalDate.of(2026, 11, 2), "Monthly Salary", new BigDecimal("3200.00"), Transaction.Type.INCOME, Category.OTHER));
                    transactions.add(new Transaction("TX-002", "CHK-101", LocalDate.of(2026, 11, 4), "Supermarket Groceries", new BigDecimal("145.50"), Transaction.Type.EXPENSE, Category.FOOD));
                    transactions.add(new Transaction("TX-003", "CRD-202", LocalDate.of(2026, 11, 8), "Fine Dining Dinner", new BigDecimal("185.00"), Transaction.Type.EXPENSE, Category.FOOD));
                    transactions.add(new Transaction("TX-004", "CHK-101", LocalDate.of(2026, 11, 10), "Concert Tickets", new BigDecimal("120.00"), Transaction.Type.EXPENSE, Category.ENTERTAINMENT));
                    try {
                        CsvStorage.saveTransactions(CSV_FILE, transactions);
                    } catch (Exception ignored) {}
                    System.out.println("Sample starter transactions loaded and saved to CSV.");
                    break;

                case "11":
                    runAutomatedDemonstrations();
                    break;

                case "12":
                    running = false;
                    System.out.println("\nExiting BudgetWise. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid selection. Please choose 1-12.");
            }
        }
    }

    /**
     * Renders a modern fintech progress bar using solid block and light shade characters.
     */
    public static String renderProgressBar(BigDecimal spent, BigDecimal limit, int width) {
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            return "[" + "░".repeat(Math.max(1, width)) + "]";
        }
        double ratio = spent.divide(limit, 4, RoundingMode.HALF_UP).doubleValue();
        int filled = Math.min(width, (int) Math.round(ratio * width));
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < filled; i++) sb.append("█");
        for (int i = filled; i < width; i++) sb.append("░");
        sb.append("]");
        return sb.toString();
    }

    /**
     * Executes the 3 distinct defense scenarios required by the project specifications.
     */
    public static void runAutomatedDemonstrations() {
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        } catch (Exception ignored) {}
        System.out.println("\n=============================================================");
        System.out.println("   BUDGETWISE — 3-SCENARIO ACADEMIC DEFENSE DEMONSTRATION");
        System.out.println("=============================================================");

        YearMonth nov2026 = YearMonth.of(2026, 11);
        CheckingAccount chk = new CheckingAccount("CHK-101", "Checking Account", new BigDecimal("1200.00"));
        CreditAccount crd = new CreditAccount("CRD-202", "Credit Card", new BigDecimal("0.00"), new BigDecimal("1000.00"));

        List<Budget> budgets = new ArrayList<>();
        Budget foodBudget = new Budget(Category.FOOD, nov2026, new BigDecimal("300.00"));
        budgets.add(foodBudget);

        FinancialGoal laptopGoal = new FinancialGoal("New Laptop", new BigDecimal("1200.00"), new BigDecimal("400.00"), YearMonth.of(2027, 3));

        List<Transaction> txList = new ArrayList<>();
        txList.add(new Transaction("TX-1", "CHK-101", LocalDate.of(2026, 11, 2), "Work Salary", new BigDecimal("2500.00"), Transaction.Type.INCOME, Category.OTHER));
        txList.add(new Transaction("TX-2", "CHK-101", LocalDate.of(2026, 11, 3), "Weekly Groceries", new BigDecimal("95.00"), Transaction.Type.EXPENSE, Category.FOOD));

        SpendingAnalyzer analyzer = new SpendingAnalyzer(new MonthlyTotalStrategy());
        // Register Observer Pattern alert listener
        analyzer.addAlertListener(alert ->
                System.out.println("  [OBSERVER NOTIFIED] " + alert.getSeverity() + " alert emitted in real-time!"));

        SavingsAdvisor advisor = new SavingsAdvisor();

        // --- SCENARIO 1: NORMAL SAFE SPENDING & INTER-ACCOUNT TRANSFER ---
        System.out.println("\n>>> SCENARIO 1: Safe Spending, Overdraft Invariant & Account Transfer <<<");
        System.out.printf("Checking balance: $%.2f | Deposit $500 -> ", chk.getBalance());
        chk.deposit(new BigDecimal("500.00"));
        System.out.printf("New balance: $%.2f%n", chk.getBalance());

        System.out.println("Testing Checking Account zero-overdraft invariant (attempt withdraw $2000):");
        try {
            chk.withdraw(new BigDecimal("2000.00"));
        } catch (BudgetWiseException e) {
            System.out.println("  [ENFORCED] " + e.getMessage() + " (Error Code: " + e.getErrorCode() + ")");
        } catch (IllegalStateException e) {
            System.out.println("  [ENFORCED] " + e.getMessage());
        }

        System.out.println("Demonstrating Inter-Account Transfer ($200 from Checking to Credit Account):");
        boolean transferOk = chk.transferTo(crd, new BigDecimal("200.00"), "Pay Off Credit Balance");
        System.out.printf("  Transfer Success: %b | Checking: $%.2f | Credit Balance: $%.2f%n",
                transferOk, chk.getBalance(), crd.getBalance());

        BigDecimal spentS1 = analyzer.calculateSpending(nov2026, Category.FOOD, txList);
        System.out.printf("Food spending: $%.2f of $%.2f budget (%.1f%%) %s - Status: NORMAL%n",
                spentS1, foodBudget.getLimit(), foodBudget.calculateUsagePercentage(spentS1),
                renderProgressBar(spentS1, foodBudget.getLimit(), 20));

        // --- SCENARIO 2: BUDGET THRESHOLD EXCEEDED & ANOMALY ALERT ---
        System.out.println("\n>>> SCENARIO 2: Budget Exceeded Threshold & Anomaly Alerts (Observer Pattern) <<<");
        System.out.println("Adding large expense: $240.00 at 'Luxury Seafood Restaurant'...");
        Transaction largeTx = new Transaction("TX-3", "CRD-202", LocalDate.of(2026, 11, 15), "Luxury Seafood Restaurant",
                new BigDecimal("240.00"), Transaction.Type.EXPENSE, Category.FOOD);
        txList.add(largeTx);

        List<Alert> alerts = analyzer.runAnalysis(nov2026, txList, budgets);
        for (Alert a : alerts) {
            System.out.println("  ALERT TRIGGERED: " + a);
        }

        BigDecimal updatedFood = analyzer.calculateSpending(nov2026, Category.FOOD, txList);
        System.out.printf("Updated Food Utilization: %s $%.2f / $%.2f (%.1f%%)%n",
                renderProgressBar(updatedFood, foodBudget.getLimit(), 20),
                updatedFood, foodBudget.getLimit(), foodBudget.calculateUsagePercentage(updatedFood));

        // --- SCENARIO 3: STRATEGY SWAPPING, COMPARABLE SORTING & AI COACHING ---
        System.out.println("\n>>> SCENARIO 3: Pluggable Strategy Swapping, Sorting & Official Statement <<<");
        System.out.printf("Active Strategy: %s -> Total Food Spent: $%.2f%n",
                analyzer.getStrategy().getStrategyName(), analyzer.calculateSpending(nov2026, Category.FOOD, txList));

        // Pluggable strategy swap at runtime
        analyzer.setStrategy(new RollingAverageStrategy(3));
        System.out.printf("Swapped Strategy: %s -> Moving Baseline: $%.2f%n",
                analyzer.getStrategy().getStrategyName(), analyzer.calculateSpending(nov2026, Category.FOOD, txList));

        // Demonstrating Comparable & Comparator
        System.out.println("\nDemonstrating Transaction Sorting (Comparable & Comparator):");
        List<Transaction> sortedTxs = new ArrayList<>(txList);
        Collections.sort(sortedTxs); // Comparable: newest first
        System.out.println("  • Newest Transaction (via Comparable): " + sortedTxs.get(0).getDescription() + " (" + sortedTxs.get(0).getDate() + ")");
        sortedTxs.sort(Transaction.BY_AMOUNT_DESC); // Comparator: largest amount
        System.out.println("  • Largest Transaction (via Comparator): " + sortedTxs.get(0).getDescription() + " ($" + sortedTxs.get(0).getAmount() + ")");

        System.out.println("\nJava 21 Streams Category Breakdown:");
        analyzer.getCategorySpendingBreakdown(nov2026, txList).forEach((cat, amt) ->
                System.out.printf("  • %-15s: $%.2f%n", cat, amt));

        System.out.println("\nGenerating AI Savings Advice for Goal: " + laptopGoal.getName());
        List<String> advice = advisor.generateAdvice(laptopGoal, nov2026, txList);
        for (String tip : advice) {
            System.out.println("  " + tip);
        }

        int healthScore = advisor.calculateFinancialHealthScore(budgets, txList, nov2026);
        System.out.printf("%nOverall Financial Health Score: %d/100 [%s]%n",
                healthScore, advisor.getHealthRating(healthScore));

        System.out.println("\n" + analyzer.generateMonthlyStatement(nov2026, chk, txList, budgets));

        System.out.println("=============================================================");
        System.out.println("           ALL 3 DEFENSE SCENARIOS COMPLETED 100%");
        System.out.println("=============================================================\n");
    }
}

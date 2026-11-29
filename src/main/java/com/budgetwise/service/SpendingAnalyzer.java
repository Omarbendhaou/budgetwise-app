package com.budgetwise.service;

import com.budgetwise.model.Account;
import com.budgetwise.model.Alert;
import com.budgetwise.model.Budget;
import com.budgetwise.model.Category;
import com.budgetwise.model.Transaction;
import com.budgetwise.rule.AlertListener;
import com.budgetwise.rule.BudgetThresholdRule;
import com.budgetwise.rule.LargePurchaseRule;
import com.budgetwise.rule.SpendingRule;
import com.budgetwise.strategy.MonthlyTotalStrategy;
import com.budgetwise.strategy.SpendingStrategy;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller service orchestrating transactions, budgets, strategies, and anomaly rules.
 * Implements the Strategy Pattern (pluggable analytics) and the Observer Pattern (real-time alert listeners).
 */
public class SpendingAnalyzer {
    private SpendingStrategy strategy;
    private final List<SpendingRule> rules;
    private final List<AlertListener> alertListeners;

    public SpendingAnalyzer(SpendingStrategy strategy) {
        this.strategy = (strategy != null) ? strategy : new MonthlyTotalStrategy();
        this.rules = new ArrayList<>();
        this.rules.add(new BudgetThresholdRule());
        this.rules.add(new LargePurchaseRule());
        this.alertListeners = new ArrayList<>();
    }

    public SpendingAnalyzer() {
        this(new MonthlyTotalStrategy());
    }

    public void setStrategy(SpendingStrategy strategy) {
        if (strategy != null) {
            this.strategy = strategy;
        }
    }

    public SpendingStrategy getStrategy() {
        return strategy;
    }

    public void addRule(SpendingRule rule) {
        if (rule != null) {
            this.rules.add(rule);
        }
    }

    public List<SpendingRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    /**
     * Registers an observer for real-time alert notifications (Observer Pattern).
     */
    public void addAlertListener(AlertListener listener) {
        if (listener != null && !alertListeners.contains(listener)) {
            alertListeners.add(listener);
        }
    }

    /**
     * Unregisters an alert observer.
     */
    public void removeAlertListener(AlertListener listener) {
        alertListeners.remove(listener);
    }

    public BigDecimal calculateSpending(YearMonth month, Category category, List<Transaction> transactions) {
        return strategy.calculateSpending(month, category, transactions);
    }

    /**
     * Uses Java 21 Streams & Lambdas to aggregate category spending.
     */
    public Map<Category, BigDecimal> getCategorySpendingBreakdown(YearMonth month, List<Transaction> transactions) {
        if (transactions == null || month == null) {
            return Collections.emptyMap();
        }
        return transactions.stream()
                .filter(tx -> tx.getType() == Transaction.Type.EXPENSE)
                .filter(tx -> YearMonth.from(tx.getDate()).equals(month))
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }

    /**
     * Evaluates active spending rules, deduplicating alerts and notifying registered observers.
     */
    public List<Alert> runAnalysis(YearMonth month, List<Transaction> transactions, List<Budget> budgets) {
        List<Alert> alerts = new ArrayList<>();
        if (transactions == null || month == null) {
            return alerts;
        }

        for (Transaction tx : transactions) {
            if (tx.getType() == Transaction.Type.EXPENSE && YearMonth.from(tx.getDate()).equals(month)) {
                Budget matchingBudget = null;
                if (budgets != null) {
                    for (Budget b : budgets) {
                        if (b.getCategory() == tx.getCategory() && b.getMonth().equals(month)) {
                            matchingBudget = b;
                            break;
                        }
                    }
                }
                for (SpendingRule rule : rules) {
                    Alert alert = rule.evaluate(tx, transactions, matchingBudget);
                    if (alert != null && !alerts.contains(alert)) {
                        alerts.add(alert);
                        notifyListeners(alert);
                    }
                }
            }
        }
        return alerts;
    }

    /**
     * Evaluates a newly added transaction in real time against active rules,
     * immediately notifying all registered AlertListener observers (Observer Pattern).
     */
    public List<Alert> evaluateTransaction(Transaction tx, List<Transaction> allTransactions, List<Budget> budgets) {
        List<Alert> triggered = new ArrayList<>();
        if (tx == null || tx.getType() != Transaction.Type.EXPENSE) {
            return triggered;
        }
        YearMonth month = YearMonth.from(tx.getDate());
        Budget matchingBudget = null;
        if (budgets != null) {
            for (Budget b : budgets) {
                if (b.getCategory() == tx.getCategory() && b.getMonth().equals(month)) {
                    matchingBudget = b;
                    break;
                }
            }
        }
        for (SpendingRule rule : rules) {
            Alert alert = rule.evaluate(tx, allTransactions, matchingBudget);
            if (alert != null && !triggered.contains(alert)) {
                triggered.add(alert);
                notifyListeners(alert);
            }
        }
        return triggered;
    }

    private void notifyListeners(Alert alert) {
        for (AlertListener listener : alertListeners) {
            listener.onAlertTriggered(alert);
        }
    }

    /**
     * Generates a formal, human-readable monthly statement.
     */
    public String generateMonthlyStatement(YearMonth month, Account account, List<Transaction> transactions, List<Budget> budgets) {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append(String.format("             BUDGETWISE OFFICIAL MONTHLY STATEMENT (%s)%n", month));
        sb.append("==================================================================\n");
        if (account != null) {
            sb.append(String.format("Account: %s | ID: %s | Current Balance: $%.2f%n",
                    account.getName(), account.getId(), account.getBalance()));
        }

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;
        if (transactions != null) {
            for (Transaction tx : transactions) {
                if (YearMonth.from(tx.getDate()).equals(month)) {
                    if (tx.getType() == Transaction.Type.INCOME) {
                        totalIncome = totalIncome.add(tx.getAmount());
                    } else {
                        totalExpenses = totalExpenses.add(tx.getAmount());
                    }
                }
            }
        }
        BigDecimal netSavings = totalIncome.subtract(totalExpenses);

        sb.append(String.format("Total Monthly Income:   +$%.2f%n", totalIncome));
        sb.append(String.format("Total Monthly Expenses: -$%.2f%n", totalExpenses));
        sb.append(String.format("Net Savings Flow:       %s$%.2f%n",
                (netSavings.compareTo(BigDecimal.ZERO) >= 0 ? "+" : ""), netSavings));
        sb.append("------------------------------------------------------------------\n");
        sb.append("CATEGORY BUDGET BREAKDOWN:\n");

        if (budgets != null && !budgets.isEmpty()) {
            for (Budget b : budgets) {
                if (b.getMonth().equals(month)) {
                    BigDecimal spent = calculateSpending(month, b.getCategory(), transactions);
                    double pct = b.calculateUsagePercentage(spent);
                    String badge = pct >= 100.0 ? "[EXCEEDED]" : (pct >= 80.0 ? "[WARNING]" : "[NORMAL]");
                    sb.append(String.format("  • %-15s: Spent $%7.2f / $%7.2f (%5.1f%%) %s%n",
                            b.getCategory(), spent, b.getLimit(), pct, badge));
                }
            }
        } else {
            sb.append("  (No budgets configured for this month)\n");
        }
        sb.append("==================================================================\n");
        return sb.toString();
    }
}

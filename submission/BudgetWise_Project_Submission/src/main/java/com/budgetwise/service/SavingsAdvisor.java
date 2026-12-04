package com.budgetwise.service;

import com.budgetwise.model.Budget;
import com.budgetwise.model.Category;
import com.budgetwise.model.FinancialGoal;
import com.budgetwise.model.Transaction;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI-assisted decision support service generating personalized savings recommendations
 * and holistic financial health evaluations.
 */
public class SavingsAdvisor {

    public List<String> generateAdvice(FinancialGoal goal, YearMonth currentMonth, List<Transaction> transactions) {
        List<String> advice = new ArrayList<>();
        if (goal == null) return advice;

        BigDecimal remainingGoal = goal.getRemainingAmount();
        if (remainingGoal.compareTo(BigDecimal.ZERO) <= 0) {
            advice.add("Congratulations! You have fully achieved your financial goal: " + goal.getName());
            return advice;
        }

        BigDecimal monthlyNeeded = goal.calculateMonthlySavingsPace(currentMonth);
        advice.add(String.format("Goal '%s': Target $%.2f | Saved $%.2f | Still Needed: $%.2f",
                goal.getName(), goal.getTargetAmount(), goal.getSavedAmount(), remainingGoal));
        advice.add(String.format("Required Monthly Savings Pace: $%.2f/month until %s", monthlyNeeded, goal.getTargetMonth()));

        // Analyze discretionary spending in current month
        Map<Category, BigDecimal> spendingByCategory = new HashMap<>();
        BigDecimal totalExpenses = BigDecimal.ZERO;

        if (transactions != null) {
            for (Transaction tx : transactions) {
                if (tx.getType() == Transaction.Type.EXPENSE && YearMonth.from(tx.getDate()).equals(currentMonth)) {
                    spendingByCategory.put(tx.getCategory(),
                            spendingByCategory.getOrDefault(tx.getCategory(), BigDecimal.ZERO).add(tx.getAmount()));
                    totalExpenses = totalExpenses.add(tx.getAmount());
                }
            }
        }

        if (totalExpenses.compareTo(BigDecimal.ZERO) > 0) {
            for (Map.Entry<Category, BigDecimal> entry : spendingByCategory.entrySet()) {
                Category cat = entry.getKey();
                BigDecimal spent = entry.getValue();
                double percentOfTotal = spent.divide(totalExpenses, 4, RoundingMode.HALF_UP).doubleValue() * 100.0;

                // Recommend cuts on discretionary categories (Food, Entertainment, Other) if >= 20% of expenses
                if ((cat == Category.FOOD || cat == Category.ENTERTAINMENT || cat == Category.OTHER) && percentOfTotal >= 20.0) {
                    BigDecimal suggestedCut = spent.multiply(new BigDecimal("0.25")).setScale(2, RoundingMode.HALF_UP);
                    double coverage = (monthlyNeeded.compareTo(BigDecimal.ZERO) > 0)
                            ? Math.min(100.0, suggestedCut.divide(monthlyNeeded, 2, RoundingMode.HALF_UP).doubleValue() * 100.0)
                            : 100.0;

                    advice.add(String.format("AI Suggestion: You spent $%.2f (%.1f%% of expenses) on %s. Reducing this by 25%% (save $%.2f) covers %.0f%% of your monthly goal target!",
                            spent, percentOfTotal, cat, suggestedCut, coverage));
                }
            }
        }

        return advice;
    }

    /**
     * Calculates an overall Financial Health Score (0 - 100) based on budget discipline.
     */
    public int calculateFinancialHealthScore(List<Budget> budgets, List<Transaction> transactions, YearMonth month) {
        int score = 100;
        if (budgets == null || budgets.isEmpty()) return score;

        int overBudgetCount = 0;
        int warningCount = 0;

        for (Budget b : budgets) {
            BigDecimal spent = BigDecimal.ZERO;
            if (transactions != null) {
                for (Transaction tx : transactions) {
                    if (tx.getType() == Transaction.Type.EXPENSE &&
                        tx.getCategory() == b.getCategory() &&
                        YearMonth.from(tx.getDate()).equals(month)) {
                        spent = spent.add(tx.getAmount());
                    }
                }
            }
            double usage = b.calculateUsagePercentage(spent);
            if (usage >= 100.0) {
                overBudgetCount++;
            } else if (usage >= 80.0) {
                warningCount++;
            }
        }

        score -= (overBudgetCount * 25);
        score -= (warningCount * 10);
        return Math.max(0, Math.min(100, score));
    }

    /**
     * Returns a human-readable rating badge based on score.
     */
    public String getHealthRating(int score) {
        if (score >= 90) return "EXCELLENT DISCIPLINE";
        if (score >= 75) return "GOOD - MINOR BUDGET PRESSURE";
        if (score >= 50) return "MODERATE - BUDGET ATTENTION NEEDED";
        return "CRITICAL - MULTIPLE BUDGETS EXCEEDED";
    }

    /**
     * Simulates the financial impact of a proposed purchase without mutating account or transaction state.
     * Evaluates category budget utilization, Financial Health Score delta, and goal progress impact (AI Sandbox).
     */
    public String simulatePurchaseImpact(Category category, BigDecimal proposedAmount,
                                         List<Budget> budgets, List<Transaction> transactions,
                                         YearMonth month, FinancialGoal goal) {
        if (proposedAmount == null || proposedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Simulation error: Proposed purchase amount must be greater than zero.";
        }

        // 1. Calculate current spending in category
        BigDecimal currentCategorySpent = BigDecimal.ZERO;
        if (transactions != null) {
            for (Transaction tx : transactions) {
                if (tx.getType() == Transaction.Type.EXPENSE &&
                    tx.getCategory() == category &&
                    YearMonth.from(tx.getDate()).equals(month)) {
                    currentCategorySpent = currentCategorySpent.add(tx.getAmount());
                }
            }
        }
        BigDecimal simulatedCategorySpent = currentCategorySpent.add(proposedAmount);

        // Find matching budget
        Budget matchingBudget = null;
        if (budgets != null) {
            for (Budget b : budgets) {
                if (b.getCategory() == category && b.getMonth().equals(month)) {
                    matchingBudget = b;
                    break;
                }
            }
        }

        // 2. Health score delta simulation
        int currentScore = calculateFinancialHealthScore(budgets, transactions, month);
        List<Transaction> simulatedTxs = new ArrayList<>(transactions != null ? transactions : List.of());
        simulatedTxs.add(new Transaction("SIM-001", "SIM", java.time.LocalDate.now(), "Simulated Purchase",
                proposedAmount, Transaction.Type.EXPENSE, category));
        int simulatedScore = calculateFinancialHealthScore(budgets, simulatedTxs, month);
        int scoreDelta = simulatedScore - currentScore;

        // 3. Goal impact
        BigDecimal monthlyGoalNeeded = (goal != null) ? goal.calculateMonthlySavingsPace(month) : BigDecimal.ZERO;

        StringBuilder sb = new StringBuilder();
        sb.append("\n==================================================================\n");
        sb.append(String.format("       AI 'WHAT-IF' PURCHASE SIMULATION REPORT (%s)%n", category));
        sb.append("==================================================================\n");
        sb.append(String.format("Proposed Purchase Amount  : $%.2f%n", proposedAmount));
        sb.append(String.format("Category                  : %s%n", category));

        if (matchingBudget != null) {
            double currentUsage = matchingBudget.calculateUsagePercentage(currentCategorySpent);
            double simulatedUsage = matchingBudget.calculateUsagePercentage(simulatedCategorySpent);
            sb.append(String.format("Current Budget Utilization: $%.2f / $%.2f (%.1f%%)%n",
                    currentCategorySpent, matchingBudget.getLimit(), currentUsage));
            sb.append(String.format("Projected Utilization     : $%.2f / $%.2f (%.1f%%)%n",
                    simulatedCategorySpent, matchingBudget.getLimit(), simulatedUsage));

            if (simulatedUsage >= 100.0) {
                BigDecimal overBy = simulatedCategorySpent.subtract(matchingBudget.getLimit());
                sb.append(String.format("  >>> [CRITICAL ALERT] This purchase will EXCEED your %s budget by $%.2f!%n", category, overBy));
            } else if (simulatedUsage >= 80.0) {
                sb.append(String.format("  >>> [WARNING ALERT] This purchase will push %s into the WARNING zone (>= 80%% utilization).%n", category));
            } else {
                sb.append(String.format("  >>> [SAFE] This purchase remains within your %s limit ($%.2f remaining).%n",
                        category, matchingBudget.getLimit().subtract(simulatedCategorySpent)));
            }
        } else {
            sb.append(String.format("Category %s has no active monthly budget limit.%n", category));
        }

        sb.append(String.format("%nFinancial Health Score    : %d/100 -> %d/100 (%+d pts) [%s]%n",
                currentScore, simulatedScore, scoreDelta, getHealthRating(simulatedScore)));

        if (goal != null && monthlyGoalNeeded.compareTo(BigDecimal.ZERO) > 0) {
            double monthsDelay = proposedAmount.divide(monthlyGoalNeeded, 2, RoundingMode.HALF_UP).doubleValue();
            sb.append(String.format("Goal Impact ('%s'): Would consume %.1f month(s) worth of your $%.2f/mo savings pace!%n",
                    goal.getName(), monthsDelay, monthlyGoalNeeded));
        }

        // AI Recommendation Engine
        sb.append("\nAI Decision Recommendation:\n");
        if (matchingBudget != null && simulatedCategorySpent.compareTo(matchingBudget.getLimit()) > 0) {
            sb.append("  • [RECOMMENDED ACTION: RECONSIDER OR DELAY] Purchasing now breaches your budget.\n");
            sb.append(String.format("    Consider waiting for next month's budget, or finding a lower-cost option under $%.2f.%n",
                    matchingBudget.getLimit().subtract(currentCategorySpent).max(BigDecimal.ZERO)));
        } else if (proposedAmount.compareTo(new BigDecimal("150.00")) > 0) {
            sb.append("  • [RECOMMENDED ACTION: PROCEED WITH CAUTION] Triggers Large Purchase Rule (> $150.00).\n");
            sb.append("    Ensure this is a necessary expenditure before confirming.\n");
        } else {
            sb.append("  • [RECOMMENDED ACTION: APPROVED] This purchase comfortably fits your current budget plan.\n");
        }
        sb.append("==================================================================\n");

        return sb.toString();
    }
}

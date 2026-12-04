package com.budgetwise.service;

import com.budgetwise.model.Budget;
import com.budgetwise.model.Category;
import com.budgetwise.model.FinancialGoal;
import com.budgetwise.model.Transaction;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying financial goal pace calculation and savings advice generation.
 */
public class SavingsAdvisorTest {

    @Test
    public void testGoalPaceCalculationAndRecommendations() {
        // Goal: $1200 target, $400 saved, 4 months to deadline -> $200/month needed
        FinancialGoal goal = new FinancialGoal("Emergency", new BigDecimal("1200.00"), new BigDecimal("400.00"), YearMonth.of(2027, 3));
        assertEquals(new BigDecimal("200.00"), goal.calculateMonthlySavingsPace(YearMonth.of(2026, 11)));

        List<Transaction> txs = new ArrayList<>();
        txs.add(new Transaction("T1", "A1", LocalDate.of(2026, 11, 2), "Restaurant Dinner", new BigDecimal("250.00"), Transaction.Type.EXPENSE, Category.FOOD));
        txs.add(new Transaction("T2", "A1", LocalDate.of(2026, 11, 5), "Groceries", new BigDecimal("150.00"), Transaction.Type.EXPENSE, Category.FOOD));

        SavingsAdvisor advisor = new SavingsAdvisor();
        List<String> advice = advisor.generateAdvice(goal, YearMonth.of(2026, 11), txs);

        assertFalse(advice.isEmpty());
        // Should contain advice suggesting food reduction
        assertTrue(advice.stream().anyMatch(msg -> msg.contains("AI Suggestion") && msg.contains("FOOD")));
    }

    @Test
    public void testFinancialHealthScoreCalculation() {
        YearMonth month = YearMonth.of(2026, 11);
        List<Budget> budgets = new ArrayList<>();
        budgets.add(new Budget(Category.FOOD, month, new BigDecimal("200.00")));
        budgets.add(new Budget(Category.TRANSPORTATION, month, new BigDecimal("100.00")));

        List<Transaction> txs = new ArrayList<>();
        // Food: $250 -> 125% (over budget -> -25)
        txs.add(new Transaction("T1", "A1", LocalDate.of(2026, 11, 2), "Food", new BigDecimal("250.00"), Transaction.Type.EXPENSE, Category.FOOD));
        // Transport: $20 -> 20% (normal -> no penalty)
        txs.add(new Transaction("T2", "A1", LocalDate.of(2026, 11, 3), "Bus", new BigDecimal("20.00"), Transaction.Type.EXPENSE, Category.TRANSPORTATION));

        SavingsAdvisor advisor = new SavingsAdvisor();
        int score = advisor.calculateFinancialHealthScore(budgets, txs, month);
        assertEquals(75, score);
        assertEquals("GOOD - MINOR BUDGET PRESSURE", advisor.getHealthRating(score));
    }

    @Test
    public void testSimulatePurchaseImpact() {
        YearMonth month = YearMonth.of(2026, 11);
        List<Budget> budgets = List.of(new Budget(Category.FOOD, month, new BigDecimal("200.00")));
        List<Transaction> txs = List.of(new Transaction("T1", "A1", LocalDate.of(2026, 11, 2), "Groceries",
                new BigDecimal("150.00"), Transaction.Type.EXPENSE, Category.FOOD));
        FinancialGoal goal = new FinancialGoal("Trip", new BigDecimal("1000.00"), new BigDecimal("200.00"), YearMonth.of(2027, 3));

        SavingsAdvisor advisor = new SavingsAdvisor();
        // Proposed purchase of $100.00 will push Food from $150 to $250 (125% -> exceeds budget)
        String report = advisor.simulatePurchaseImpact(Category.FOOD, new BigDecimal("100.00"), budgets, txs, month, goal);

        assertNotNull(report);
        assertTrue(report.contains("AI 'WHAT-IF' PURCHASE SIMULATION REPORT"));
        assertTrue(report.contains("CRITICAL ALERT"));
        assertTrue(report.contains("RECONSIDER OR DELAY"));
    }
}

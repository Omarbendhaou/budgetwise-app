package com.budgetwise.rule;

import com.budgetwise.model.Account;
import com.budgetwise.model.Alert;
import com.budgetwise.model.Budget;
import com.budgetwise.model.Category;
import com.budgetwise.model.CheckingAccount;
import com.budgetwise.model.Transaction;
import com.budgetwise.service.SpendingAnalyzer;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying spending rule evaluations, the Observer Pattern, and statement generation.
 */
public class SpendingRuleTest {

    @Test
    public void testBudgetThresholdRuleDetectsWarningAndExceeded() {
        Budget budget = new Budget(Category.FOOD, YearMonth.of(2026, 11), new BigDecimal("100.00"));
        BudgetThresholdRule rule = new BudgetThresholdRule();

        List<Transaction> txs = new ArrayList<>();
        Transaction tx1 = new Transaction("T1", "A1", LocalDate.of(2026, 11, 2), "Groceries", new BigDecimal("85.00"), Transaction.Type.EXPENSE, Category.FOOD);
        txs.add(tx1);

        Alert warningAlert = rule.evaluate(tx1, txs, budget);
        assertNotNull(warningAlert);
        assertEquals(Alert.Severity.WARNING, warningAlert.getSeverity());

        // Add expense pushing past 100%
        Transaction tx2 = new Transaction("T2", "A1", LocalDate.of(2026, 11, 4), "Snacks", new BigDecimal("25.00"), Transaction.Type.EXPENSE, Category.FOOD);
        txs.add(tx2);

        Alert criticalAlert = rule.evaluate(tx2, txs, budget);
        assertNotNull(criticalAlert);
        assertEquals(Alert.Severity.CRITICAL, criticalAlert.getSeverity());
    }

    @Test
    public void testLargePurchaseRuleFlagsExpensesAboveThreshold() {
        LargePurchaseRule rule = new LargePurchaseRule(new BigDecimal("150.00"));

        Transaction smallTx = new Transaction("T1", "A1", LocalDate.now(), "Book", new BigDecimal("45.00"), Transaction.Type.EXPENSE, Category.ENTERTAINMENT);
        assertNull(rule.evaluate(smallTx, List.of(smallTx), null));

        Transaction largeTx = new Transaction("T2", "A1", LocalDate.now(), "TV Monitor", new BigDecimal("250.00"), Transaction.Type.EXPENSE, Category.ENTERTAINMENT);
        Alert alert = rule.evaluate(largeTx, List.of(largeTx), null);
        assertNotNull(alert);
        assertEquals(Alert.Severity.WARNING, alert.getSeverity());
    }

    @Test
    public void testObserverPatternAlertNotification() {
        SpendingAnalyzer analyzer = new SpendingAnalyzer();
        List<Alert> receivedAlerts = new ArrayList<>();

        // Register lambda as AlertListener observer
        analyzer.addAlertListener(receivedAlerts::add);

        YearMonth month = YearMonth.of(2026, 11);
        Budget budget = new Budget(Category.FOOD, month, new BigDecimal("100.00"));
        Transaction largeTx = new Transaction("T1", "A1", LocalDate.of(2026, 11, 10), "Expensive Dinner",
                new BigDecimal("200.00"), Transaction.Type.EXPENSE, Category.FOOD);

        List<Alert> alerts = analyzer.runAnalysis(month, List.of(largeTx), List.of(budget));

        assertFalse(alerts.isEmpty());
        assertEquals(alerts.size(), receivedAlerts.size());
        assertEquals(alerts.get(0).getMessage(), receivedAlerts.get(0).getMessage());
    }

    @Test
    public void testCategorySpendingBreakdownAndMonthlyStatement() {
        SpendingAnalyzer analyzer = new SpendingAnalyzer();
        YearMonth month = YearMonth.of(2026, 11);

        List<Transaction> txs = new ArrayList<>();
        txs.add(new Transaction("T1", "A1", LocalDate.of(2026, 11, 1), "Salary", new BigDecimal("3000.00"), Transaction.Type.INCOME, Category.OTHER));
        txs.add(new Transaction("T2", "A1", LocalDate.of(2026, 11, 5), "Food 1", new BigDecimal("50.00"), Transaction.Type.EXPENSE, Category.FOOD));
        txs.add(new Transaction("T3", "A1", LocalDate.of(2026, 11, 12), "Food 2", new BigDecimal("75.00"), Transaction.Type.EXPENSE, Category.FOOD));

        // Test stream breakdown
        Map<Category, BigDecimal> breakdown = analyzer.getCategorySpendingBreakdown(month, txs);
        assertEquals(new BigDecimal("125.00"), breakdown.get(Category.FOOD));

        // Test statement generator
        Account acc = new CheckingAccount("CHK-1", "My Checking", new BigDecimal("2875.00"));
        String stmt = analyzer.generateMonthlyStatement(month, acc, txs, List.of(new Budget(Category.FOOD, month, new BigDecimal("200.00"))));

        assertNotNull(stmt);
        assertTrue(stmt.contains("BUDGETWISE OFFICIAL MONTHLY STATEMENT"));
        assertTrue(stmt.contains("Total Monthly Income:   +$3000.00"));
        assertTrue(stmt.contains("Total Monthly Expenses: -$125.00"));
        assertTrue(stmt.contains("Net Savings Flow:       +$2875.00"));
    }
}

package com.budgetwise.model;

import com.budgetwise.exception.BudgetWiseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying Account invariants and Transaction sorting contracts.
 * Demonstrates standard tests and JUnit 5 parameterized tests.
 */
public class AccountTest {

    @Test
    public void testCheckingAccountDepositAndValidWithdraw() {
        CheckingAccount acc = new CheckingAccount("CHK-1", "Test Checking", new BigDecimal("100.00"));
        acc.deposit(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("150.00"), acc.getBalance());

        assertTrue(acc.canWithdraw(new BigDecimal("150.00")));
        acc.withdraw(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("100.00"), acc.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"10.00", "50.00", "250.75", "1000.00"})
    public void testParameterizedDeposits(String amountStr) {
        CheckingAccount acc = new CheckingAccount("CHK-P", "Param Checking", BigDecimal.ZERO);
        BigDecimal amt = new BigDecimal(amountStr);
        acc.deposit(amt);
        assertEquals(amt, acc.getBalance());
    }

    @Test
    public void testCheckingAccountZeroOverdraftFloor() {
        CheckingAccount acc = new CheckingAccount("CHK-1", "Test Checking", new BigDecimal("50.00"));
        assertFalse(acc.canWithdraw(new BigDecimal("50.01")));
        BudgetWiseException ex = assertThrows(BudgetWiseException.class, () -> acc.withdraw(new BigDecimal("50.01")));
        assertEquals(BudgetWiseException.ErrorCode.INSUFFICIENT_FUNDS, ex.getErrorCode());
    }

    @Test
    public void testCreditAccountAllowsSpendingIntoCreditLimit() {
        CreditAccount acc = new CreditAccount("CRD-1", "Test Credit", new BigDecimal("0.00"), new BigDecimal("500.00"));
        assertTrue(acc.canWithdraw(new BigDecimal("300.00")));
        acc.withdraw(new BigDecimal("300.00"));
        assertEquals(new BigDecimal("-300.00"), acc.getBalance());

        // Attempting to withdraw beyond credit limit should fail
        assertFalse(acc.canWithdraw(new BigDecimal("250.00"))); // 300 + 250 = 550 > 500
        BudgetWiseException ex = assertThrows(BudgetWiseException.class, () -> acc.withdraw(new BigDecimal("250.00")));
        assertEquals(BudgetWiseException.ErrorCode.CREDIT_LIMIT_EXCEEDED, ex.getErrorCode());
    }

    @Test
    public void testInterAccountTransferSuccess() {
        CheckingAccount source = new CheckingAccount("CHK-1", "Source Checking", new BigDecimal("500.00"));
        CreditAccount target = new CreditAccount("CRD-1", "Target Credit", new BigDecimal("-200.00"), new BigDecimal("1000.00"));

        boolean transferred = source.transferTo(target, new BigDecimal("150.00"), "Pay debt");
        assertTrue(transferred);
        assertEquals(new BigDecimal("350.00"), source.getBalance());
        assertEquals(new BigDecimal("-50.00"), target.getBalance());
    }

    @Test
    public void testInterAccountTransferInsufficientFundsFails() {
        CheckingAccount source = new CheckingAccount("CHK-1", "Source Checking", new BigDecimal("50.00"));
        CreditAccount target = new CreditAccount("CRD-1", "Target Credit", new BigDecimal("0.00"), new BigDecimal("1000.00"));

        boolean transferred = source.transferTo(target, new BigDecimal("100.00"), "Overdraft transfer");
        assertFalse(transferred);
        assertEquals(new BigDecimal("50.00"), source.getBalance()); // Unchanged
    }

    @Test
    public void testTransactionComparableAndComparator() {
        Transaction txOld = new Transaction("TX-1", "CHK-1", LocalDate.of(2026, 11, 1), "Old Tx", new BigDecimal("20.00"), Transaction.Type.EXPENSE, Category.FOOD);
        Transaction txNew = new Transaction("TX-2", "CHK-1", LocalDate.of(2026, 11, 10), "New Tx", new BigDecimal("100.00"), Transaction.Type.EXPENSE, Category.ENTERTAINMENT);

        List<Transaction> list = new ArrayList<>();
        list.add(txOld);
        list.add(txNew);

        // Natural sort (Comparable): newest first
        Collections.sort(list);
        assertEquals("TX-2", list.get(0).getId());

        // Comparator sort: highest amount first
        list.sort(Transaction.BY_AMOUNT_DESC);
        assertEquals("TX-2", list.get(0).getId());
        assertEquals(new BigDecimal("100.00"), list.get(0).getAmount());
    }
}

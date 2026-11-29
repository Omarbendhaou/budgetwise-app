package com.budgetwise.model;

import com.budgetwise.exception.BudgetWiseException;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Abstract base class representing a bank account with fundamental financial invariants.
 * Provides polymorphic withdrawal mechanics and inter-account fund transfers.
 */
public abstract class Account {
    private final String id;
    private final String name;
    protected BigDecimal balance;

    protected Account(String id, String name, BigDecimal balance) {
        this.id = Objects.requireNonNull(id, "Account ID cannot be null");
        this.name = Objects.requireNonNull(name, "Account name cannot be null");
        this.balance = Objects.requireNonNull(balance, "Balance cannot be null");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BudgetWiseException(BudgetWiseException.ErrorCode.INVALID_AMOUNT,
                    "Deposit amount must be strictly positive");
        }
        this.balance = this.balance.add(amount);
    }

    /**
     * Polymorphic withdrawal validation rule.
     */
    public abstract boolean canWithdraw(BigDecimal amount);

    /**
     * Polymorphic withdrawal execution.
     */
    public abstract void withdraw(BigDecimal amount);

    /**
     * Executes an atomic transfer from this account to a destination account.
     * Demonstrates inter-object messaging, polymorphism, and invariant enforcement.
     */
    public boolean transferTo(Account targetAccount, BigDecimal amount, String description) {
        if (targetAccount == null) {
            throw new BudgetWiseException(BudgetWiseException.ErrorCode.TRANSFER_FAILED,
                    "Target account cannot be null");
        }
        if (targetAccount == this) {
            throw new BudgetWiseException(BudgetWiseException.ErrorCode.TRANSFER_FAILED,
                    "Cannot transfer funds to the same account");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BudgetWiseException(BudgetWiseException.ErrorCode.INVALID_AMOUNT,
                    "Transfer amount must be strictly positive");
        }
        if (!canWithdraw(amount)) {
            return false;
        }

        // Atomic transfer: debit source, credit target
        this.withdraw(amount);
        targetAccount.deposit(amount);
        return true;
    }

    /**
     * Account classification label.
     */
    public abstract String getAccountType();

    @Override
    public String toString() {
        return String.format("[%s] %s (ID: %s) - Balance: $%.2f", getAccountType(), name, id, balance);
    }
}

package com.budgetwise.exception;

/**
 * Domain-specific exception hierarchy for BudgetWise financial errors and invariant violations.
 * Extends IllegalStateException for seamless backward compatibility.
 */
public class BudgetWiseException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public enum ErrorCode {
        INSUFFICIENT_FUNDS,
        CREDIT_LIMIT_EXCEEDED,
        INVALID_AMOUNT,
        TRANSFER_FAILED,
        BUDGET_EXCEEDED
    }

    private final ErrorCode errorCode;

    public BudgetWiseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BudgetWiseException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        return String.format("[BudgetWiseException: %s] %s", errorCode, getMessage());
    }
}

package com.ayush.expense_tracker_system.exception.handler.custom;

public class BudgetAccessDeniedException extends RuntimeException {
    public BudgetAccessDeniedException(String message) {
        super(message);
    }
}

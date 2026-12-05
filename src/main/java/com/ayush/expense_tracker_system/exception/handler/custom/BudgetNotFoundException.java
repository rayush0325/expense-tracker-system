package com.ayush.expense_tracker_system.exception.handler.custom;

public class BudgetNotFoundException extends RuntimeException {
    public BudgetNotFoundException(String message) {
        super(message);
    }
}

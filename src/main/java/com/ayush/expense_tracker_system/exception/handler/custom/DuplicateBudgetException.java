package com.ayush.expense_tracker_system.exception.handler.custom;

public class DuplicateBudgetException extends RuntimeException {
    public DuplicateBudgetException(String message) {
        super(message);
    }
}

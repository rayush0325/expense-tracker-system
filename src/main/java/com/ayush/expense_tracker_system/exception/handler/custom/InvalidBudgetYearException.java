package com.ayush.expense_tracker_system.exception.handler.custom;

public class InvalidBudgetYearException extends RuntimeException {
    public InvalidBudgetYearException(String message) {
        super(message);
    }
}

package com.ayush.expense_tracker_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class CategoryExpenseSum {
    private Long categoryId;
    private String categoryName;
    private BigDecimal expenseSum;
}

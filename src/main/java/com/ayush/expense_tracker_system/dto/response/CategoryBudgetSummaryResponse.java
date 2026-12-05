package com.ayush.expense_tracker_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class CategoryBudgetSummaryResponse {
    private Long categoryId;
    private Long budgetId;
    private String categoryName;
    private BigDecimal budgetAmount;
    private BigDecimal spentAmount;
    private BigDecimal remaining;
    private Boolean overBudget;
    private BigDecimal percentUsed;
}

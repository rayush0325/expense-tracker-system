package com.ayush.expense_tracker_system.repository.projection;

import java.math.BigDecimal;

public interface CategoryBudgetSummaryProjection {
    Long getCategoryId();
    Long getBudgetId();
    String getCategoryName();
    BigDecimal getBudgetAmount();
    BigDecimal getSpentAmount();
}

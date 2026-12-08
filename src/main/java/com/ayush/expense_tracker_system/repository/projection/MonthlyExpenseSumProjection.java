package com.ayush.expense_tracker_system.repository.projection;

import java.math.BigDecimal;


public interface MonthlyExpenseSumProjection {
    Integer getMonth();
    BigDecimal getExpenseSum();
    Integer getExpenseCount();

}

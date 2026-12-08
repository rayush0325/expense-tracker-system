package com.ayush.expense_tracker_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class MonthlyExpenseSumResponse {
    private Integer month;
    private BigDecimal expenseSum;
    private Integer expenseCount;
}

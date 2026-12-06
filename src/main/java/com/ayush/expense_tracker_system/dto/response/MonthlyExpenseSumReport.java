package com.ayush.expense_tracker_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@Getter
public class MonthlyExpenseSumReport {
    private List<MonthlyExpenseSum> monthlyExpenseSums;
    private Integer year;
    private BigDecimal yearTotal;
}

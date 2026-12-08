package com.ayush.expense_tracker_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Getter
public class CategoryExpenseSumReport {
    private LocalDate from, to;
    private List<CategoryExpenseSum> categoryExpenseSums;
    private BigDecimal expenseTotal;
}

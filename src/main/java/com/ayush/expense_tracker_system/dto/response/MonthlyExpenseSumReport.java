package com.ayush.expense_tracker_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Getter
public class MonthlyExpenseSumReport {
    private List<MonthlyExpenseSumResponse> monthlyExpenseSums;
    private LocalDate startDate, endDate;
    private BigDecimal periodTotal;

}

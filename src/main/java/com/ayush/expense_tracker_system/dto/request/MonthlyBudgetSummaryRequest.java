package com.ayush.expense_tracker_system.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class MonthlyBudgetSummaryRequest {
    @Min(value = 1, message = "month must be at least 1")
    @Max(value = 12, message = "month can be at most 12")
    private Integer month;
    private Integer year;
}

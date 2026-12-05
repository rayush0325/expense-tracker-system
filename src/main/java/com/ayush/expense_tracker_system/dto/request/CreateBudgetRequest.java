package com.ayush.expense_tracker_system.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@Getter
@Setter
public class CreateBudgetRequest {
    @NotNull(message = "category id cannot be empty")
    @Positive(message = "categoryId must be positive")
    private Long categoryId;

    @NotNull(message = "month cannot be empty")
    @Min(value = 1, message = "month must be at least 1")
    @Max(value = 12, message = "month can be at most 12")
    private Integer month;

    @NotNull(message =  "year cannot be empty")
    private Integer year;

    @NotNull(message = "amount cannot be empty")
    @Positive(message = "amount must be positive")
    private BigDecimal amount;
}

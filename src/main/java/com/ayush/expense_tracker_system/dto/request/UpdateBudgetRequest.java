package com.ayush.expense_tracker_system.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@Getter
@Setter
public class UpdateBudgetRequest {

    @Positive(message = "categoryId must be positive")
    private Long categoryId;

    @Min(value = 1, message = "month must be at least 1")
    @Max(value = 12, message = "month can be at most 12")
    private Integer month;

    private Integer year;

    @Positive(message = "amount must be positive")
    private BigDecimal amount;
}

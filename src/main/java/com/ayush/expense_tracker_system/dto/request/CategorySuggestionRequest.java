package com.ayush.expense_tracker_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CategorySuggestionRequest {
    @NotBlank(message = "description must not be empty")
    private String description;
}

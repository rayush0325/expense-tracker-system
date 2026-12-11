package com.ayush.expense_tracker_system.dto.response;

import com.ayush.expense_tracker_system.model.SuggestSource;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CategorySuggestionResponse {
    private Long categoryId;
    private String categoryName;
    private SuggestSource strategy;
}

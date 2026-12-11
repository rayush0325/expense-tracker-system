package com.ayush.expense_tracker_system.controller;

import com.ayush.expense_tracker_system.dto.request.CategorySuggestionRequest;
import com.ayush.expense_tracker_system.dto.response.CategorySuggestionResponse;
import com.ayush.expense_tracker_system.service.CategorySuggestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/suggest")
public class CategorySuggestionController {
    private final CategorySuggestionService categorySuggestionService;

    public CategorySuggestionController(CategorySuggestionService categorySuggestionService) {
        this.categorySuggestionService = categorySuggestionService;
    }

    @PostMapping
    public ResponseEntity<CategorySuggestionResponse> getCategorySuggestion(@Valid @RequestBody CategorySuggestionRequest request){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(categorySuggestionService.getCategorySuggestion(request));
    }
}

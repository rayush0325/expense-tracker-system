package com.ayush.expense_tracker_system.controller;

import com.ayush.expense_tracker_system.dto.request.BudgetFilterRequest;
import com.ayush.expense_tracker_system.dto.request.MonthlyBudgetSummaryRequest;
import com.ayush.expense_tracker_system.dto.request.CreateBudgetRequest;
import com.ayush.expense_tracker_system.dto.request.UpdateBudgetRequest;
import com.ayush.expense_tracker_system.dto.response.BudgetResponse;
import com.ayush.expense_tracker_system.dto.response.ErrorResponse;
import com.ayush.expense_tracker_system.dto.response.CategoryBudgetSummaryResponse;
import com.ayush.expense_tracker_system.exception.handler.custom.DuplicateBudgetException;
import com.ayush.expense_tracker_system.exception.handler.custom.InvalidBudgetYearException;
import com.ayush.expense_tracker_system.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping("/")
    public ResponseEntity<BudgetResponse> createBudget(@Valid @RequestBody CreateBudgetRequest createBudgetRequest){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(budgetService.createBudget(createBudgetRequest));
    }

    @GetMapping("/")
    public ResponseEntity<Page<BudgetResponse>> getBudgets(Pageable pageable, @Valid @ModelAttribute BudgetFilterRequest budgetFilterRequest){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(budgetService.getBudgets(pageable, budgetFilterRequest));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetResponse> updateBudget (@PathVariable Long id,  @Valid @RequestBody UpdateBudgetRequest updateBudgetRequest){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(budgetService.updateBudget(id, updateBudgetRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable Long id){
        budgetService.deleteBudget(id);
        return ResponseEntity
                .noContent()
                .build();
    }

    @GetMapping("/status/")
    public ResponseEntity<Page<CategoryBudgetSummaryResponse>> 	getMonthlyCategoryBudgetSummary(Pageable pageable, @ModelAttribute MonthlyBudgetSummaryRequest monthlyBudgetSummaryRequest){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(budgetService.getMonthlyCategoryBudgetSummary(pageable, monthlyBudgetSummaryRequest));
    }

    @ExceptionHandler(DuplicateBudgetException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateBudgetException(DuplicateBudgetException exception){
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(InvalidBudgetYearException.class)
    public ResponseEntity<ErrorResponse> handleInvalidBudgetYearException(InvalidBudgetYearException exception){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(exception.getMessage()));
    }

}

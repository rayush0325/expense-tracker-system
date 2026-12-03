package com.ayush.expense_tracker_system.service;

import com.ayush.expense_tracker_system.dto.request.BudgetFilterRequest;
import com.ayush.expense_tracker_system.dto.request.CreateBudgetRequest;
import com.ayush.expense_tracker_system.dto.request.MonthlyBudgetSummaryRequest;
import com.ayush.expense_tracker_system.dto.request.UpdateBudgetRequest;
import com.ayush.expense_tracker_system.dto.response.BudgetResponse;
import com.ayush.expense_tracker_system.dto.response.CategoryBudgetSummaryResponse;
import com.ayush.expense_tracker_system.exception.handler.custom.*;
import com.ayush.expense_tracker_system.model.Budget;
import com.ayush.expense_tracker_system.model.Category;
import com.ayush.expense_tracker_system.model.User;
import com.ayush.expense_tracker_system.repository.BudgetRepository;
import com.ayush.expense_tracker_system.repository.CategoryRepository;
import com.ayush.expense_tracker_system.repository.projection.CategoryBudgetSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    public BudgetService(BudgetRepository budgetRepository, CategoryRepository categoryRepository, CurrentUserService currentUserService) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.currentUserService = currentUserService;
    }

    public BudgetResponse createBudget(CreateBudgetRequest createBudgetRequest) {

        validateBudgetYear(createBudgetRequest.getYear());

        User user = currentUserService.getCurrentUser();

        Category selectedcategory = getCategoryOrThrow(createBudgetRequest.getCategoryId());
        validateCategoryAccess(selectedcategory, user);


        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                user.getId(),
                selectedcategory.getId(),
                createBudgetRequest.getMonth(),
                createBudgetRequest.getYear()
        )) {
            throw new DuplicateBudgetException("budget already exists");
        }

        return mapToBudgetResponse(budgetRepository.save(new Budget(
                createBudgetRequest.getAmount(),
                createBudgetRequest.getMonth(),
                createBudgetRequest.getYear(),
                user,
                selectedcategory
        )));
    }

    public Page<BudgetResponse> getBudgets(Pageable pageable, BudgetFilterRequest budgetFilterRequest){
        if (budgetFilterRequest.getYear() != null){
            validateBudgetYear(budgetFilterRequest.getYear());
        }
        User user = currentUserService.getCurrentUser();
        return budgetRepository.filterBudgets(pageable,  user.getId(), budgetFilterRequest.getMonth(), budgetFilterRequest.getYear())
                .map(budget -> mapToBudgetResponse(budget));
    }


    public BudgetResponse updateBudget(Long id, UpdateBudgetRequest updateBudgetRequest){
        User user = currentUserService.getCurrentUser();
        Budget selectedBudget = getBudgetOrThrow(id);

        validateBudgetAccess(selectedBudget, user);

        if(updateBudgetRequest.getAmount() != null){
            selectedBudget.setAmount(updateBudgetRequest.getAmount());
        }

        if (updateBudgetRequest.getMonth() != null){
            selectedBudget.setMonth(updateBudgetRequest.getMonth());
        }

        if (updateBudgetRequest.getYear() != null){
            validateBudgetYear(updateBudgetRequest.getYear());
            selectedBudget.setYear(updateBudgetRequest.getYear());
        }

        if (updateBudgetRequest.getCategoryId() != null){
            Category selectedCategory = getCategoryOrThrow(updateBudgetRequest.getCategoryId());
            validateCategoryAccess(selectedCategory, user);
            selectedBudget.setCategory(selectedCategory);
        }

        if(budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYearAndIdNot(
                user.getId(),
                selectedBudget.getCategory().getId(),
                selectedBudget.getMonth(),
                selectedBudget.getYear(),
                id
        )){
            throw new DuplicateBudgetException("budget already exists");
        }


        return mapToBudgetResponse(budgetRepository.save(selectedBudget));
    }

    public void deleteBudget(Long id){
        User user = currentUserService.getCurrentUser();
        Budget selectedBudget = getBudgetOrThrow(id);
        validateBudgetAccess(selectedBudget, user);

        budgetRepository.delete(selectedBudget);
    }

    public Page<CategoryBudgetSummaryResponse> 	getMonthlyCategoryBudgetSummary(Pageable pageable, MonthlyBudgetSummaryRequest monthlyBudgetSummaryRequest){
        User user = currentUserService.getCurrentUser();
        YearMonth yearMonth = YearMonth.of(monthlyBudgetSummaryRequest.getYear(), monthlyBudgetSummaryRequest.getMonth());
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.plusMonths(1).atDay(1);

        return budgetRepository.findMonthlyCategoryBudgetSummary(pageable, user.getId(), monthlyBudgetSummaryRequest.getMonth(), monthlyBudgetSummaryRequest.getYear(), startDate, endDate)
                .map(this::mapToCategoryBudgetSummaryResponse);
    }


    private CategoryBudgetSummaryResponse mapToCategoryBudgetSummaryResponse(CategoryBudgetSummaryProjection projection){
        BigDecimal remaining = null, percentUsed = null;
        Boolean overBudget = null;
        BigDecimal budgetAmount = projection.getBudgetAmount(), spentAmount = projection.getSpentAmount();
        if(projection.getBudgetAmount() != null){
            remaining = budgetAmount.subtract(spentAmount);
            percentUsed = spentAmount
                    .multiply(BigDecimal.valueOf(100))
                    .divide(budgetAmount, 2, RoundingMode.HALF_UP);
            overBudget = budgetAmount.compareTo(spentAmount) > 0;
        }


        return new CategoryBudgetSummaryResponse(
                projection.getCategoryId(),
                projection.getCategoryName(),
                projection.getBudgetAmount(),
                projection.getSpentAmount(),
                remaining,
                overBudget,
                percentUsed
        );
    }

    private BudgetResponse mapToBudgetResponse(Budget budget) {
        return new BudgetResponse(
                budget.getId(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getMonth(),
                budget.getYear(),
                budget.getAmount()
        );
    }

    private Budget getBudgetOrThrow(Long id){
        return budgetRepository.findById(id)
                .orElseThrow(() -> new BudgetNotFoundException("budget not found"));
    }

    private void validateBudgetAccess(Budget budget, User user){
        if (!budget.getUser().getId().equals(user.getId())){
            throw new BudgetAccessDeniedException("budget access denied");
        }
    }

    private void validateCategoryAccess(Category category, User user) {
        if (category.getUser() != null && !category.getUser().getId().equals(user.getId())) {
            throw new CategoryAccessDeniedException("category access denied");
        }
    }

    private Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("category not found"));
    }

    private void validateBudgetYear(Integer year){
        if (year < LocalDate.now().getYear()){
            throw new InvalidBudgetYearException("budget year must be current year or later");
        }
    }
}

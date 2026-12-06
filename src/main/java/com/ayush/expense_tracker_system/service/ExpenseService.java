package com.ayush.expense_tracker_system.service;

import com.ayush.expense_tracker_system.dto.request.CreateExpenseRequest;
import com.ayush.expense_tracker_system.dto.request.ExpenseFilterRequest;
import com.ayush.expense_tracker_system.dto.request.UpdateExpenseRequest;
import com.ayush.expense_tracker_system.dto.response.BudgetWarning;
import com.ayush.expense_tracker_system.dto.response.ExpenseResponse;
import com.ayush.expense_tracker_system.exception.handler.custom.*;
import com.ayush.expense_tracker_system.model.Budget;
import com.ayush.expense_tracker_system.model.Category;
import com.ayush.expense_tracker_system.model.Expense;
import com.ayush.expense_tracker_system.model.User;
import com.ayush.expense_tracker_system.repository.BudgetRepository;
import com.ayush.expense_tracker_system.repository.CategoryRepository;
import com.ayush.expense_tracker_system.repository.ExpenseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final CurrentUserService currentUserService;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;

    public ExpenseService(ExpenseRepository expenseRepository, CurrentUserService currentUserService, CategoryRepository categoryRepository, BudgetRepository budgetRepository) {
        this.expenseRepository = expenseRepository;
        this.currentUserService = currentUserService;
        this.categoryRepository = categoryRepository;
        this.budgetRepository = budgetRepository;
    }

    public ExpenseResponse createExpense(CreateExpenseRequest createExpenseRequest) {
        User currentUser = currentUserService.getCurrentUser();
        Category selectedCategory = getCategoryOrThrow(createExpenseRequest.getCategoryId());
        validateCategoryAccess(selectedCategory, currentUser);

        LocalDate expenseDate = createExpenseRequest.getExpenseDate();
        if (expenseDate == null) {
            expenseDate = LocalDate.now();
        }


        Expense expense = new Expense(
                createExpenseRequest.getDescription(),
                createExpenseRequest.getAmount(),
                expenseDate,
                selectedCategory,
                currentUserService.getCurrentUser()
        );

        Expense savedExpense = expenseRepository.save(expense);
        BudgetWarning budgetWarning = getBudgetWarning(savedExpense);
        ExpenseResponse expenseResponse = mapToExpenseResponse(savedExpense);
        expenseResponse.setBudgetWarning(budgetWarning);
        return expenseResponse;

    }

    public ExpenseResponse updateExpense(UpdateExpenseRequest updateExpenseRequest, Long id) {

        Expense selectedExpense = getExpenseOrThrow(id);

        User user = currentUserService.getCurrentUser();
        validateExpenseAccess(user, selectedExpense);

        if (updateExpenseRequest.getAmount() != null) {
            selectedExpense.setAmount(updateExpenseRequest.getAmount());
        }
        if (updateExpenseRequest.getDescription() != null) {
            selectedExpense.setDescription(updateExpenseRequest.getDescription());
        }
        if (updateExpenseRequest.getExpenseDate() != null) {
            selectedExpense.setExpenseDate(updateExpenseRequest.getExpenseDate());
        }
        if (updateExpenseRequest.getCategoryId() != null) {
            Category newCategory = getCategoryOrThrow(updateExpenseRequest.getCategoryId());
            validateCategoryAccess(newCategory, user);
            selectedExpense.setCategory(newCategory);
        }


        Expense savedExpense = expenseRepository.save(selectedExpense);
        BudgetWarning budgetWarning = getBudgetWarning(savedExpense);
        ExpenseResponse expenseResponse = mapToExpenseResponse(savedExpense);
        expenseResponse.setBudgetWarning(budgetWarning);
        return expenseResponse;

    }

    public Page<ExpenseResponse> getExpenses(Pageable pageable, ExpenseFilterRequest expenseFilterRequest) {
        User user = currentUserService.getCurrentUser();
        if (expenseFilterRequest.getCategoryId() != null) {
            Category category = getCategoryOrThrow(expenseFilterRequest.getCategoryId());
            validateCategoryAccess(category, user);
        }
        LocalDate from = expenseFilterRequest.getFrom(), to = expenseFilterRequest.getTo();
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidDateRangeException("from is after to");
        }

        return expenseRepository.filterExpenses(
                        pageable,
                        user.getId(),
                        expenseFilterRequest.getCategoryId(),
                        expenseFilterRequest.getFrom(),
                        expenseFilterRequest.getTo()
                )
                .map(expense -> mapToExpenseResponse(expense));


    }

    public void deleteExpense(Long id) {
        Expense selectedExpense = getExpenseOrThrow(id);
        validateExpenseAccess(currentUserService.getCurrentUser(), selectedExpense);

        expenseRepository.delete(selectedExpense);
    }

    private BudgetWarning getBudgetWarning(Expense expense) {

        LocalDate expenseDate = expense.getExpenseDate();
        Integer year = expenseDate.getYear(), month = expenseDate.getMonthValue();
        Optional<Budget> optional = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                expense.getUser().getId(),
                expense.getCategory().getId(),
                month,
                year
        );

        if (optional.isEmpty()) return null;

        Budget budget = optional.get();

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.plusMonths(1).atDay(1);

        BigDecimal spentAmount = expenseRepository.sumMonthlyExpenseSumForCategory(
                budget.getUser().getId(),
                budget.getCategory().getId(),
                startDate,
                endDate
        );

        if (budget.getAmount().compareTo(spentAmount) >= 0) return null;

        BigDecimal overBy = spentAmount.subtract(budget.getAmount());

        String warningMessage = String.format("%s budget exceeded by %s",
                budget.getCategory().getName(),
                overBy
        );
        return new BudgetWarning(
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getAmount(),
                spentAmount,
                overBy,
                month,
                year,
                warningMessage
        );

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

    private ExpenseResponse mapToExpenseResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getAmount(),
                expense.getDescription(),
                expense.getExpenseDate(),
                expense.getCategory().getId(),
                expense.getCategory().getName(),
                expense.getUser().getId()
        );
    }

    private Expense getExpenseOrThrow(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ExpenseNotFoundException("expense not found"));
    }

    private void validateExpenseAccess(User user, Expense expense) {
        if (!expense.getUser().getId().equals(user.getId())) {
            throw new ExpenseAccessDeniedException("expense access denied");
        }
    }
}

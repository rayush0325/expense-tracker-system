package com.ayush.expense_tracker_system.service;

import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSum;
import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSumReport;
import com.ayush.expense_tracker_system.dto.response.MonthlyExpenseSum;
import com.ayush.expense_tracker_system.dto.response.MonthlyExpenseSumReport;
import com.ayush.expense_tracker_system.exception.handler.custom.InvalidDateRangeException;
import com.ayush.expense_tracker_system.model.User;
import com.ayush.expense_tracker_system.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final CurrentUserService currentUserService;

    public ReportService(ReportRepository reportRepository, CurrentUserService currentUserService) {
        this.reportRepository = reportRepository;
        this.currentUserService = currentUserService;
    }

    public MonthlyExpenseSumReport getMonthlyExpenseSumReport(Integer year) {
        User user = currentUserService.getCurrentUser();
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = startDate.plusYears(1);
        Map<Integer, MonthlyExpenseSum> map = reportRepository.findMonthlyExpenseSum(user.getId(), startDate, endDate)
                .stream()
                .collect(Collectors.toMap(
                        monthlyExpenseSum -> monthlyExpenseSum.getMonth(),
                        monthlyExpenseSum -> monthlyExpenseSum

                ));

        BigDecimal yearTotal = BigDecimal.ZERO;
        List<MonthlyExpenseSum> expenseSumList = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            BigDecimal expenseSum = BigDecimal.ZERO;
            if (map.containsKey(month)) {
                expenseSum = map.get(month).getExpenseSum();
                yearTotal = yearTotal.add(expenseSum);
            }
            MonthlyExpenseSum monthlyExpenseSum = new MonthlyExpenseSum(month, expenseSum);
            expenseSumList.add(monthlyExpenseSum);
        }

        return new MonthlyExpenseSumReport(
                expenseSumList,
                year,
                yearTotal
        );
    }

    public CategoryExpenseSumReport getCategoryExpenseSum(LocalDate startDate, LocalDate endDate){
        if (startDate != null && endDate != null && startDate.isAfter(endDate   )) {
            throw new InvalidDateRangeException("from is after to");
        }
        User user = currentUserService.getCurrentUser();

        List<CategoryExpenseSum> categoryExpenseSums = reportRepository.findCategoryExpenseSum(user.getId(),  startDate, endDate);

        BigDecimal expenseTotal = BigDecimal.ZERO;
        for (CategoryExpenseSum categoryExpenseSum : categoryExpenseSums){
            expenseTotal = expenseTotal.add(categoryExpenseSum.getExpenseSum());
        }

        return new CategoryExpenseSumReport(startDate, endDate, categoryExpenseSums, expenseTotal);
    }

}

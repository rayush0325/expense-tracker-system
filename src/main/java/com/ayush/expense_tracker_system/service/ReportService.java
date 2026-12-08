package com.ayush.expense_tracker_system.service;

import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSum;
import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSumReport;
import com.ayush.expense_tracker_system.dto.response.MonthlyExpenseSumResponse;
import com.ayush.expense_tracker_system.repository.projection.MonthlyExpenseSumProjection;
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


    public MonthlyExpenseSumReport getMonthlyExpenseSumReport(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidDateRangeException("startDate is after endDate");
        }
        User user = currentUserService.getCurrentUser();

        Map<Integer, MonthlyExpenseSumProjection> map = reportRepository.findMonthlyExpenseSum(user.getId(), startDate, endDate)
                .stream()
                .collect(Collectors.toMap(
                        monthlyExpenseSum -> monthlyExpenseSum.getMonth(),
                        monthlyExpenseSum -> monthlyExpenseSum

                ));

        BigDecimal periodTotal = BigDecimal.ZERO;
        List<MonthlyExpenseSumResponse> expenseSumList = new ArrayList<>();

        int startMonth = startDate.getMonthValue(), endMonth = endDate.getMonthValue();
        for (int month = startMonth; month != endMonth + 1; month++) {
            if(month == 13) { month = 1;}

            BigDecimal expenseSum = BigDecimal.ZERO;
            int expenseCount = 0;
            if (map.containsKey(month)) {

                expenseSum = map.get(month).getExpenseSum();
                expenseCount = map.get(month).getExpenseCount();
                periodTotal = periodTotal.add(expenseSum);
            }
            MonthlyExpenseSumResponse monthlyExpenseSum = new MonthlyExpenseSumResponse(month, expenseSum, expenseCount);
            expenseSumList.add(monthlyExpenseSum);
        }

        return new MonthlyExpenseSumReport(
                expenseSumList,
                startDate,
                endDate,
                periodTotal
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

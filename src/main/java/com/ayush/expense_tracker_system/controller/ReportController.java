package com.ayush.expense_tracker_system.controller;

import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSumReport;
import com.ayush.expense_tracker_system.dto.response.MonthlyExpenseSumReport;
import com.ayush.expense_tracker_system.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/report")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlyExpenseSumReport> getMonthlyExpenseSumReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reportService.getMonthlyExpenseSumReport(startDate, endDate));
    }

    @GetMapping("/category/")
    public ResponseEntity<CategoryExpenseSumReport> getCategoryExpenseSumReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reportService.getCategoryExpenseSum(startDate, endDate));
    }
}

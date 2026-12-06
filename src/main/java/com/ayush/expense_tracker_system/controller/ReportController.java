package com.ayush.expense_tracker_system.controller;

import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSumReport;
import com.ayush.expense_tracker_system.dto.response.MonthlyExpenseSumReport;
import com.ayush.expense_tracker_system.service.ReportService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    public ResponseEntity<MonthlyExpenseSumReport> getMonthlyExpenseSumReport(@RequestParam @Min(value = 2000, message = "year must be 2000 or greater") @Max(2100) Integer year ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reportService.getMonthlyExpenseSumReport(year));
    }

    @GetMapping("/category/")
    public ResponseEntity<CategoryExpenseSumReport> getCategoryExpenseSumReport(@RequestParam LocalDate from, @RequestParam LocalDate to ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(reportService.getCategoryExpenseSum(from, to));
    }
}

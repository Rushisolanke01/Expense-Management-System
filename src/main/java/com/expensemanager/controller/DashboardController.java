package com.expensemanager.controller;

import com.expensemanager.dto.DashboardResponse;
import com.expensemanager.dto.MonthlyReport;
import com.expensemanager.dto.CategoryReport;
import com.expensemanager.dto.YearlyReport;

import com.expensemanager.service.DashboardService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    // Dashboard Summary
    @GetMapping("/summary")
    public DashboardResponse getDashboardSummary() {

        return dashboardService.getDashboardSummary();
    }

    // Monthly Report
    @GetMapping("/monthly")
    public List<MonthlyReport> getMonthlyReport(
            @RequestParam(required = false) Integer year) {

        return dashboardService.getMonthlyReport(
                resolveYear(year));
    }

    // Category-wise Report
    @GetMapping("/category-wise")
    public List<CategoryReport> getCategoryWiseReport(
            @RequestParam(required = false) Integer year) {

        return dashboardService.getCategoryWiseReport(
                resolveYear(year));
    }

    // Yearly Report
    @GetMapping("/yearly")
    public YearlyReport getYearlyReport(
            @RequestParam(required = false) Integer year) {

        return dashboardService.getYearlyReport(
                resolveYear(year));
    }

    private int resolveYear(Integer year) {

        int selectedYear = year == null
                ? LocalDate.now().getYear()
                : year;

        if (selectedYear < 1000 || selectedYear > 9999) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid year");
        }

        return selectedYear;
    }
}
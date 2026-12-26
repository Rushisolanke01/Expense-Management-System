package com.expensemanager.dto;

import java.math.BigDecimal;

public record YearlyReport(

        int year,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance,
        BigDecimal paid,
        BigDecimal pending

) {
}
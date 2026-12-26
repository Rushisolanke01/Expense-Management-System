package com.expensemanager.dto;

import java.math.BigDecimal;

public record MonthlyReport(

        String month,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal balance

) {
}
package com.expensemanager.dto;

import java.math.BigDecimal;

public record CategoryReport(

        String category,
        BigDecimal amount

) {
}
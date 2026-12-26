package com.expensemanager.dto;

import java.math.BigDecimal;

public record DashboardResponse(

        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netBalance,
        BigDecimal totalPaid,
        BigDecimal totalPending,

        long totalTransactions,
        long totalUsers,
        long totalBranches,
        long totalCategories,

        long paidTransactions,
        long pendingTransactions,
        long partialTransactions

) {
}
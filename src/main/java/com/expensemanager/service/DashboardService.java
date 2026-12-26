package com.expensemanager.service;

import com.expensemanager.dto.DashboardResponse;
import com.expensemanager.entity.Transaction;
import com.expensemanager.repository.TransactionRepository;
import com.expensemanager.repository.UserRepository;
import com.expensemanager.repository.BranchRepository;
import com.expensemanager.repository.CategoryRepository;
import com.expensemanager.dto.MonthlyReport;
import com.expensemanager.dto.CategoryReport;
import com.expensemanager.dto.YearlyReport;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final CategoryRepository categoryRepository;

    public DashboardService(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            BranchRepository branchRepository,
            CategoryRepository categoryRepository) {

        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.categoryRepository = categoryRepository;
    }

    public DashboardResponse getDashboardSummary() {

        List<Transaction> transactions =
                transactionRepository.findAll();

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalPending = BigDecimal.ZERO;

        long paidTransactions = 0;
        long pendingTransactions = 0;
        long partialTransactions = 0;

        for (Transaction transaction : transactions) {

            BigDecimal total =
                    safeAmount(transaction.getTotalAmount());

            if ("INCOME".equalsIgnoreCase(transaction.getType())) {

                totalIncome = totalIncome.add(total);

            } else if ("EXPENSE".equalsIgnoreCase(transaction.getType())) {

                totalExpense = totalExpense.add(total);
            }

            totalPaid = totalPaid.add(
                    safeAmount(transaction.getPaidAmount()));

            totalPending = totalPending.add(
                    safeAmount(transaction.getPendingAmount()));

            if ("PAID".equalsIgnoreCase(transaction.getStatus())) {

                paidTransactions++;

            } else if ("PENDING".equalsIgnoreCase(transaction.getStatus())) {

                pendingTransactions++;

            } else if ("PARTIAL".equalsIgnoreCase(transaction.getStatus())) {

                partialTransactions++;
            }
        }

        BigDecimal netBalance =
                totalIncome.subtract(totalExpense);

        return new DashboardResponse(

                totalIncome,
                totalExpense,
                netBalance,
                totalPaid,
                totalPending,

                transactions.size(),
                userRepository.count(),
                branchRepository.count(),
                categoryRepository.count(),

                paidTransactions,
                pendingTransactions,
                partialTransactions
        );
    }

    private BigDecimal safeAmount(BigDecimal amount) {

        return amount == null
                ? BigDecimal.ZERO
                : amount;
    }

    public List<MonthlyReport> getMonthlyReport(int year) {

        List<Transaction> transactions = transactionRepository.findByTransactionDateBetween(
                        LocalDate.of(year, 1, 1),
                        LocalDate.of(year, 12, 31));

        List<MonthlyReport> reports = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {

            BigDecimal income = BigDecimal.ZERO;
            BigDecimal expense = BigDecimal.ZERO;

            for (Transaction transaction : transactions) {

                if (transaction.getTransactionDate()
                        .getMonthValue() == month) {

                    BigDecimal amount =
                            safeAmount(transaction.getTotalAmount());

                    if ("INCOME".equalsIgnoreCase(
                            transaction.getType())) {

                        income = income.add(amount);

                    } else if ("EXPENSE".equalsIgnoreCase(
                            transaction.getType())) {

                        expense = expense.add(amount);
                    }
                }
            }

            reports.add(new MonthlyReport(
                    Month.of(month).name(),
                    income,
                    expense,
                    income.subtract(expense)
            ));
        }

        return reports;
    }

    public List<CategoryReport> getCategoryWiseReport(int year) {

        List<Transaction> transactions =
                transactionRepository.findByTransactionDateBetween(
                        LocalDate.of(year, 1, 1),
                        LocalDate.of(year, 12, 31));

        Map<String, BigDecimal> categoryMap = new TreeMap<>();

        for (Transaction transaction : transactions) {

            if ("EXPENSE".equalsIgnoreCase(
                    transaction.getType())) {

                String categoryName =
                        transaction.getCategory() == null
                                ? "Uncategorized"
                                : transaction.getCategory().getName();

                BigDecimal amount =
                        safeAmount(transaction.getTotalAmount());

                categoryMap.merge(
                        categoryName,
                        amount,
                        BigDecimal::add
                );
            }
        }

        List<CategoryReport> reports = new ArrayList<>();

        categoryMap.forEach((category, amount) ->
                reports.add(new CategoryReport(category, amount)));

        return reports;
    }

    public YearlyReport getYearlyReport(int year) {

        List<Transaction> transactions =
                transactionRepository.findByTransactionDateBetween(
                        LocalDate.of(year, 1, 1),
                        LocalDate.of(year, 12, 31));

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        BigDecimal paid = BigDecimal.ZERO;
        BigDecimal pending = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            BigDecimal total =
                    safeAmount(transaction.getTotalAmount());

            if ("INCOME".equalsIgnoreCase(
                    transaction.getType())) {

                income = income.add(total);

            } else if ("EXPENSE".equalsIgnoreCase(
                    transaction.getType())) {

                expense = expense.add(total);
            }

            paid = paid.add(
                    safeAmount(transaction.getPaidAmount()));

            pending = pending.add(
                    safeAmount(transaction.getPendingAmount()));
        }

        return new YearlyReport(
                year,
                income,
                expense,
                income.subtract(expense),
                paid,
                pending
        );
    }
}
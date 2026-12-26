package com.expensemanager.controller;

import com.expensemanager.entity.Transaction;
import com.expensemanager.service.TransactionService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService) {

        this.transactionService = transactionService;
    }

    // Get All Transactions
    @GetMapping
    public List<Transaction> getAllTransactions() {

        return transactionService.getAllTransactions();
    }

    // Get Transaction By ID
    @GetMapping("/{id}")
    public Transaction getTransactionById(
            @PathVariable Long id) {

        return transactionService.getTransactionById(id);
    }

    // Create Transaction
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction createTransaction(
            @RequestBody Transaction transaction) {

        return transactionService.createTransaction(transaction);
    }

    // Update Transaction
    @PutMapping("/{id}")
    public Transaction updateTransaction(
            @PathVariable Long id,
            @RequestBody Transaction transaction) {

        return transactionService.updateTransaction(
                id, transaction);
    }

    // Delete Transaction
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTransaction(@PathVariable Long id) {

        transactionService.deleteTransaction(id);
    }
    @GetMapping("/search")
    public Page<Transaction> searchTransactions(

            @RequestParam(required = false)
            Long transactionId,

            @RequestParam(required = false)
            String type,

            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            Long branchId,

            @RequestParam(required = false)
            Long categoryId,

            @RequestParam(required = false)
            Long userId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @RequestParam(required = false)
            String keyword,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return transactionService.searchTransactions(
                transactionId,
                type,
                status,
                branchId,
                categoryId,
                userId,
                startDate,
                endDate,
                keyword,
                page,
                size
        );
    }
}
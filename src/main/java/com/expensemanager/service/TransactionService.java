package com.expensemanager.service;
import com.expensemanager.entity.Transaction;
import com.expensemanager.repository.TransactionRepository;
import com.expensemanager.repository.BranchRepository;
import com.expensemanager.repository.CategoryRepository;
import com.expensemanager.repository.UserRepository;

import com.expensemanager.specification.TransactionSpecification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BranchRepository branchRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private String type;

    public TransactionService(
            TransactionRepository transactionRepository,
            BranchRepository branchRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.transactionRepository = transactionRepository;
        this.branchRepository = branchRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }


    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction getTransactionById(Long id) {

        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found"));
    }

    public Transaction createTransaction(Transaction transaction) {

        transaction.setId(null);

        setRelationships(transaction);

        calculateAmounts(transaction);

        return transactionRepository.save(transaction);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Transaction updateTransaction(
            Long id, Transaction transaction) {

        Transaction existing = getTransactionById(id);

        existing.setTransactionDate(
                transaction.getTransactionDate());

        existing.setParticular(transaction.getParticular());
        existing.setType(transaction.getType());
        existing.setAmount(transaction.getAmount());
        existing.setGstAmount(transaction.getGstAmount());
        existing.setTdsAmount(transaction.getTdsAmount());

        existing.setPaymentMethod(
                transaction.getPaymentMethod());

        existing.setCategory(transaction.getCategory());
        existing.setBranch(transaction.getBranch());
        existing.setUser(transaction.getUser());

        setRelationships(existing);

        calculateAmounts(existing);

        return transactionRepository.save(existing);



    }

    public void deleteTransaction(Long id) {

        Transaction transaction = getTransactionById(id);

        transactionRepository.delete(transaction);
    }

    private void setRelationships(Transaction transaction) {

        if (transaction.getCategory() == null ||
                transaction.getCategory().getId() == null ||
                transaction.getBranch() == null ||
                transaction.getBranch().getId() == null ||
                transaction.getUser() == null ||
                transaction.getUser().getId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category, Branch and User IDs are required");
        }

        transaction.setCategory(
                categoryRepository.findById(
                                transaction.getCategory().getId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Category not found")));

        transaction.setBranch(
                branchRepository.findById(
                                transaction.getBranch().getId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Branch not found")));

        transaction.setUser(
                userRepository.findById(
                                transaction.getUser().getId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User not found")));
    }

    private void calculateAmounts(Transaction transaction) {

        BigDecimal amount = transaction.getAmount();

        BigDecimal gst = transaction.getGstAmount() == null
                ? BigDecimal.ZERO
                : transaction.getGstAmount();

        BigDecimal tds = transaction.getTdsAmount() == null
                ? BigDecimal.ZERO
                : transaction.getTdsAmount();

        BigDecimal paid = transaction.getPaidAmount() == null
                ? BigDecimal.ZERO
                : transaction.getPaidAmount();

        if (amount == null ||
                amount.signum() < 0 ||
                gst.signum() < 0 ||
                tds.signum() < 0 ||
                paid.signum() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid amount");
        }

        BigDecimal total = amount.add(gst).subtract(tds);

        BigDecimal pending = total.subtract(paid);

        if (total.signum() < 0 || pending.signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid total or paid amount");
        }

        transaction.setGstAmount(gst);
        transaction.setTdsAmount(tds);
        transaction.setPaidAmount(paid);
        transaction.setTotalAmount(total);
        transaction.setPendingAmount(pending);

        if (pending.compareTo(BigDecimal.ZERO) == 0) {

            transaction.setStatus("PAID");

        } else if (paid.compareTo(BigDecimal.ZERO) == 0) {

            transaction.setStatus("PENDING");

        } else {

            transaction.setStatus("PARTIAL");
        }
    }
    public Page<Transaction> searchTransactions(

            Long transactionId,
            String type,
            String status,
            Long branchId,
            Long categoryId,
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            String keyword,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be after end date");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("transactionDate"),
                        Sort.Order.desc("id"))
        );

        return transactionRepository.findAll(

                TransactionSpecification.filterTransactions(
                        transactionId,
                        type,
                        status,
                        branchId,
                        categoryId,
                        userId,
                        startDate,
                        endDate,
                        keyword),

                pageable
        );
    }

}
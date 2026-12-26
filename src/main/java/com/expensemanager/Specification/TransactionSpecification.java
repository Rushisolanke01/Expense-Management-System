package com.expensemanager.specification;

import com.expensemanager.entity.Transaction;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionSpecification {

    public static Specification<Transaction> filterTransactions(

            Long transactionId,
            String type,
            String status,
            Long branchId,
            Long categoryId,
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            String keyword) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Transaction ID Filter
            if (transactionId != null) {

                predicates.add(
                        cb.equal(root.get("id"), transactionId));
            }

            // Transaction Type Filter
            if (type != null && !type.isBlank()) {

                predicates.add(
                        cb.equal(
                                cb.upper(root.<String>get("type")),
                                type.toUpperCase(Locale.ROOT)));
            }

            // Payment Status Filter
            if (status != null && !status.isBlank()) {

                predicates.add(
                        cb.equal(
                                cb.upper(root.<String>get("status")),
                                status.toUpperCase(Locale.ROOT)));
            }

            // Branch Filter
            if (branchId != null) {

                predicates.add(
                        cb.equal(
                                root.get("branch").get("id"),
                                branchId));
            }

            // Category Filter
            if (categoryId != null) {

                predicates.add(
                        cb.equal(
                                root.get("category").get("id"),
                                categoryId));
            }

            // User Filter
            if (userId != null) {

                predicates.add(
                        cb.equal(
                                root.get("user").get("id"),
                                userId));
            }

            // Start Date Filter
            if (startDate != null) {

                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.<LocalDate>get("transactionDate"),
                                startDate));
            }

            // End Date Filter
            if (endDate != null) {

                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.<LocalDate>get("transactionDate"),
                                endDate));
            }

            // Keyword Search
            if (keyword != null && !keyword.isBlank()) {

                String search =
                        "%" + keyword.toLowerCase(Locale.ROOT) + "%";

                predicates.add(
                        cb.like(
                                cb.lower(root.<String>get("description")),
                                search));
            }

            return cb.and(
                    predicates.toArray(new Predicate[0]));
        };
    }
}
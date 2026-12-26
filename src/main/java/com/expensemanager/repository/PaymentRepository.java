package com.expensemanager.repository;

import com.expensemanager.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    List<Payment> findByTransactionId(Long transactionId);

}
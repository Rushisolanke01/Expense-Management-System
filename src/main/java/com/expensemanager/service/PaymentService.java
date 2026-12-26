package com.expensemanager.service;


import com.expensemanager.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.expensemanager.repository.TransactionRepository;
import com.expensemanager.entity.Payment;
import com.expensemanager.entity.Transaction;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service

public class PaymentService {


    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;

    public PaymentService(PaymentRepository paymentRepository,TransactionRepository transactionRepository){

        this.paymentRepository=paymentRepository;
        this.transactionRepository=transactionRepository;
    }
    public List<Payment> getAllPayments(){
        return paymentRepository.findAll();
    }
    public Payment getPaymentByID(Long id){
        return paymentRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment Not found"));
    }

    public List<Payment> getPaymentsByTransaction(Long id) {

        return paymentRepository.findByTransactionId(id);
    }

    @Transactional
    public Payment createPayment(Payment payment){
        if(payment.getTransaction() == null || payment.getTransaction().getId() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transaction ID is required");
        }
        Transaction transaction =
                transactionRepository.findByIdForUpdate(payment.getTransaction().getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        BigDecimal amount = payment.getAmount();

        // Validate Payment Amount
        if (amount == null || amount.signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount must be greater than zero");
        }

        if (amount.compareTo(
                transaction.getPendingAmount()) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment exceeds pending amount");
        }

        // Calculate Updated Amounts
        BigDecimal paidAmount =
                transaction.getPaidAmount().add(amount);

        BigDecimal pendingAmount =
                transaction.getTotalAmount().subtract(paidAmount);

        transaction.setPaidAmount(paidAmount);
        transaction.setPendingAmount(pendingAmount);

        // Update Payment Status
        if (pendingAmount.signum() == 0) {

            transaction.setStatus("PAID");

        } else {

            transaction.setStatus("PARTIAL");
        }

        transactionRepository.save(transaction);

        payment.setId(null);
        payment.setTransaction(transaction);

        if (payment.getPaymentDate() == null) {

            payment.setPaymentDate(LocalDate.now());
        }

        return paymentRepository.save(payment);
    }
}


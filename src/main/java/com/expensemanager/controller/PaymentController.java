package com.expensemanager.controller;

import com.expensemanager.entity.Payment;
import com.expensemanager.service.PaymentService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Get All Payments
    @GetMapping
    public List<Payment> getAllPayments() {

        return paymentService.getAllPayments();
    }

    // Get Payment By ID
    @GetMapping("/{id}")
    public Payment getPaymentById(@PathVariable Long id) {

        return paymentService.getPaymentByID(id);
    }

    // Get Payments By Transaction
    @GetMapping("/transaction/{id}")
    public List<Payment> getPaymentsByTransaction(
            @PathVariable Long id) {

        return paymentService.getPaymentsByTransaction(id);
    }

    // Create Payment
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment createPayment(@RequestBody Payment payment) {

        return paymentService.createPayment(payment);
    }
}
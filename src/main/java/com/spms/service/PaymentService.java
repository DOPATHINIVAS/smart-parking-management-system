package com.spms.service;

import com.spms.dto.PaymentDTO;

import java.util.List;

public interface PaymentService {

    PaymentDTO processPayment(PaymentDTO paymentDTO);

    List<PaymentDTO> getAllPayments();

    List<PaymentDTO> getPaymentsForOwner(String ownerUsername);

    PaymentDTO getPaymentById(Long id);
}

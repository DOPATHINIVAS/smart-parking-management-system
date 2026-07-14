package com.spms.controller;

import com.spms.dto.ApiResponse;
import com.spms.dto.PaymentDTO;
import com.spms.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN"));
    }

    // GET /api/payments — ADMIN sees every payment; USER sees only payments for their own vehicles
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentDTO>>> getAllPayments(Authentication authentication) {
        List<PaymentDTO> payments = isAdmin(authentication)
                ? paymentService.getAllPayments()
                : paymentService.getPaymentsForOwner(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Payments retrieved", payments));
    }

    // GET /api/payments/{id} — Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Payment retrieved", paymentService.getPaymentById(id)));
    }

    // POST /api/payments — Process a payment manually (ADMIN / staff only, enforced in SecurityConfig)
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentDTO>> processPayment(
            @RequestBody PaymentDTO paymentDTO) {
        PaymentDTO processed = paymentService.processPayment(paymentDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment processed successfully", processed));
    }
}

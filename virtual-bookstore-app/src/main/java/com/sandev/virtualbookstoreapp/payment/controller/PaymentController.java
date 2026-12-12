package com.sandev.virtualbookstoreapp.payment.controller;

import com.sandev.virtualbookstoreapp.order.dto.response.OrderResponseDTO;
import com.sandev.virtualbookstoreapp.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create/{orderId}")
    public ResponseEntity<?> createStripeSession(
            @PathVariable String orderId,
            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(paymentService.createCheckoutSession(orderId, authentication.getName()));
    }

    @PostMapping("/callback/verify")
    public ResponseEntity<OrderResponseDTO> verifyStripePayment(
            @RequestParam String orderId,
            @RequestParam String sessionId,
            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(paymentService.verifyAndMarkPaid(orderId, sessionId, authentication.getName()));
    }
}
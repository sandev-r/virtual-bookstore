package com.sandev.virtualbookstoreapp.payment.service;

import com.sandev.virtualbookstoreapp.order.dto.response.OrderResponseDTO;

import java.util.Map;

public interface PaymentService {

    Map<String, String> createCheckoutSession(String orderId, String userEmail);

    OrderResponseDTO verifyAndMarkPaid(String orderId, String sessionId, String userEmail);
}
package com.sandev.virtualbookstoreapp.payment.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentOrderResponseDTO {
    private String internalOrderId;
    private String razorpayOrderId;
    private long amountInSubunits; // e.g., $20.00 -> 2000 cents/paise
    private String currency;       // "USD" or "INR"
    private String keyId;
    private String customerEmail;
}
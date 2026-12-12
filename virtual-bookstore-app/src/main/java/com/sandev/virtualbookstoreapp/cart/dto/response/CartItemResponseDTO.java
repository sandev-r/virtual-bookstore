package com.sandev.virtualbookstoreapp.cart.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CartItemResponseDTO {
    private String itemId;
    private String bookId;
    private String title;
    private String author;
    private BigDecimal unitPrice;
    private Integer quantity;
    private Integer availableStock;
    private BigDecimal lineSubtotal;
}
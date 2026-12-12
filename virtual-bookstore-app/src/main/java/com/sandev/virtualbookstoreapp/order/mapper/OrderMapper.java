package com.sandev.virtualbookstoreapp.order.mapper;

import com.sandev.virtualbookstoreapp.order.dto.response.OrderItemResponseDTO;
import com.sandev.virtualbookstoreapp.order.dto.response.OrderResponseDTO;
import com.sandev.virtualbookstoreapp.order.entity.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class OrderMapper {
    public OrderResponseDTO mapToResponse(Order order) {
        List<OrderItemResponseDTO> items = order.getItems().stream().map(oi -> {
            BigDecimal lineTotal = oi.getPriceAtPurchase()
                    .multiply(BigDecimal.valueOf(oi.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            return OrderItemResponseDTO.builder()
                    .bookId(oi.getBook().getId())
                    .title(oi.getBook().getTitle())
                    .author(oi.getBook().getAuthor())
                    .quantity(oi.getQuantity())
                    .priceAtPurchase(oi.getPriceAtPurchase())
                    .lineTotal(lineTotal)
                    .build();
        }).toList();

        return OrderResponseDTO.builder()
                .orderId(order.getId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}

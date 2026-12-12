package com.sandev.virtualbookstoreapp.order.service;

import com.sandev.virtualbookstoreapp.order.dto.response.OrderResponseDTO;
import java.util.List;

public interface OrderService {
    OrderResponseDTO checkout(String userEmail);
    List<OrderResponseDTO> getOrderHistory(String userEmail);
}
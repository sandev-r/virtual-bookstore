package com.sandev.virtualbookstoreapp.cart.service;

import com.sandev.virtualbookstoreapp.cart.dto.request.CartItemRequestDTO;
import com.sandev.virtualbookstoreapp.cart.dto.response.CartResponseDTO;

public interface CartService {
    CartResponseDTO getCart(String userEmail);
    CartResponseDTO addItem(String userEmail, CartItemRequestDTO request);
    CartResponseDTO updateItemQuantity(String userEmail, String bookId, Integer quantity);
    CartResponseDTO removeItem(String userEmail, String bookId);
    void clearCart(String userEmail);
}
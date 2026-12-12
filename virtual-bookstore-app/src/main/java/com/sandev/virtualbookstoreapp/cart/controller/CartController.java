package com.sandev.virtualbookstoreapp.cart.controller;

import com.sandev.virtualbookstoreapp.cart.dto.request.CartItemRequestDTO;
import com.sandev.virtualbookstoreapp.cart.dto.response.CartResponseDTO;
import com.sandev.virtualbookstoreapp.cart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponseDTO> getMyCart(Authentication authentication) {
        return ResponseEntity.ok(cartService.getCart(authentication.getName()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addItemToCart(
            Authentication authentication,
            @Valid @RequestBody CartItemRequestDTO request) {
        return ResponseEntity.ok(cartService.addItem(authentication.getName(), request));
    }

    @PatchMapping("/items/{bookId}")
    public ResponseEntity<CartResponseDTO> updateItemQuantity(
            Authentication authentication,
            @PathVariable String bookId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateItemQuantity(authentication.getName(), bookId, quantity));
    }

    @DeleteMapping("/items/{bookId}")
    public ResponseEntity<CartResponseDTO> removeItem(
            Authentication authentication,
            @PathVariable String bookId) {
        return ResponseEntity.ok(cartService.removeItem(authentication.getName(), bookId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        cartService.clearCart(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}

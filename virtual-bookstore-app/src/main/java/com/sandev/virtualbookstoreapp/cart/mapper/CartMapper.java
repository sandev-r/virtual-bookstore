package com.sandev.virtualbookstoreapp.cart.mapper;

import com.sandev.virtualbookstoreapp.book.entity.Book;
import com.sandev.virtualbookstoreapp.cart.dto.response.CartItemResponseDTO;
import com.sandev.virtualbookstoreapp.cart.dto.response.CartResponseDTO;
import com.sandev.virtualbookstoreapp.cart.entity.Cart;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class CartMapper {
    public CartResponseDTO mapToResponse(Cart cart) {
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItems = 0;

        List<CartItemResponseDTO> itemDTOs = cart.getItems().stream().map(item -> {
            Book book = item.getBook();
            // Convert book price safely to BigDecimal (works whether Book.price is BigDecimal or Double)
            BigDecimal unitPrice = BigDecimal.valueOf(book.getPrice().doubleValue()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineSubtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP);

            return CartItemResponseDTO.builder()
                    .itemId(item.getId())
                    .bookId(book.getId())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .unitPrice(unitPrice)
                    .quantity(item.getQuantity())
                    .availableStock(book.getStockQuantity() != null ? book.getStockQuantity() : 0)
                    .lineSubtotal(lineSubtotal)
                    .build();
        }).toList();

        for (CartItemResponseDTO dto : itemDTOs) {
            subtotal = subtotal.add(dto.getLineSubtotal());
            totalItems += dto.getQuantity();
        }

        return CartResponseDTO.builder()
                .cartId(cart.getId())
                .items(itemDTOs)
                .totalItems(totalItems)
                .subtotal(subtotal.setScale(2, RoundingMode.HALF_UP))
                .build();
    }
}

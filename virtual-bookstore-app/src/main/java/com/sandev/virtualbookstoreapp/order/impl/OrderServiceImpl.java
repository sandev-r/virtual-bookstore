package com.sandev.virtualbookstoreapp.order.impl;

import com.sandev.virtualbookstoreapp.book.entity.Book;
import com.sandev.virtualbookstoreapp.book.repository.BookRepository;
import com.sandev.virtualbookstoreapp.cart.entity.Cart;
import com.sandev.virtualbookstoreapp.cart.entity.CartItem;
import com.sandev.virtualbookstoreapp.cart.repository.CartRepository;
import com.sandev.virtualbookstoreapp.exception.BusinessException;
import com.sandev.virtualbookstoreapp.exception.ErrorCode;
import com.sandev.virtualbookstoreapp.order.dto.response.OrderResponseDTO;
import com.sandev.virtualbookstoreapp.order.entity.Order;
import com.sandev.virtualbookstoreapp.order.entity.OrderItem;
import com.sandev.virtualbookstoreapp.order.entity.OrderStatus;
import com.sandev.virtualbookstoreapp.order.mapper.OrderMapper;
import com.sandev.virtualbookstoreapp.order.repository.OrderRepository;
import com.sandev.virtualbookstoreapp.order.service.OrderService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponseDTO checkout(String userEmail) {
        Cart cart = cartRepository.findByUserEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST_BOOK, "Cannot checkout with an empty cart.");
        }

        Order order = Order.builder()
                .user(cart.getUser())
                .status(OrderStatus.COMPLETED)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Book book = getBook(cartItem);
            bookRepository.save(book);

            // 2. Snapshot current unit price
            BigDecimal snapshotPrice = BigDecimal.valueOf(book.getPrice().doubleValue())
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = snapshotPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            OrderItem orderItem = OrderItem.builder()
                    .book(book)
                    .quantity(cartItem.getQuantity())
                    .priceAtPurchase(snapshotPrice)
                    .build();

            order.addOrderItem(orderItem);
            totalAmount = totalAmount.add(lineTotal);
        }

        order.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        Order savedOrder = orderRepository.save(order);

        // 3. Clear cart items
        new ArrayList<>(cart.getItems()).forEach(cart::removeCartItem);
        cartRepository.save(cart);

        return this.orderMapper.mapToResponse(savedOrder);
    }

    @Override
    @Transactional
    public List<OrderResponseDTO> getOrderHistory(String userEmail) {
        return orderRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(userEmail)
                .stream()
                .map(orderMapper::mapToResponse)
                .toList();
    }

    private static @NonNull Book getBook(CartItem cartItem) {
        Book book = cartItem.getBook();
        int available = book.getStockQuantity() != null ? book.getStockQuantity() : 0;

        if (cartItem.getQuantity() > available) {
            throw new BusinessException(
                    ErrorCode.BAD_REQUEST_BOOK,
                    "Insufficient stock for '" + book.getTitle() + "'. Available: " + available
            );
        }

        // 1. Deduct stock (triggers @Version optimistic lock check on commit)
        book.setStockQuantity(available - cartItem.getQuantity());
        return book;
    }
}
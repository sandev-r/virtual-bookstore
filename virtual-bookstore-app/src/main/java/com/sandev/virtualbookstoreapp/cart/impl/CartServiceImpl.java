package com.sandev.virtualbookstoreapp.cart.impl;

import com.sandev.virtualbookstoreapp.book.entity.Book;
import com.sandev.virtualbookstoreapp.book.repository.BookRepository;
import com.sandev.virtualbookstoreapp.cart.dto.request.CartItemRequestDTO;
import com.sandev.virtualbookstoreapp.cart.dto.response.CartResponseDTO;
import com.sandev.virtualbookstoreapp.cart.entity.Cart;
import com.sandev.virtualbookstoreapp.cart.entity.CartItem;
import com.sandev.virtualbookstoreapp.cart.mapper.CartMapper;
import com.sandev.virtualbookstoreapp.cart.repository.CartRepository;
import com.sandev.virtualbookstoreapp.cart.service.CartService;
import com.sandev.virtualbookstoreapp.exception.BusinessException;
import com.sandev.virtualbookstoreapp.exception.ErrorCode;
import com.sandev.virtualbookstoreapp.user.entity.User;
import com.sandev.virtualbookstoreapp.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public CartResponseDTO getCart(String userEmail) {
        Cart cart = getOrCreateCart(userEmail);
        return this.cartMapper.mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponseDTO addItem(String userEmail, CartItemRequestDTO request) {
        Cart cart = getOrCreateCart(userEmail);
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        int availableStock = book.getStockQuantity() != null ? book.getStockQuantity() : 0;
        if (availableStock <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST_BOOK, "This book is currently out of stock.");
        }

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getBook().getId().equals(book.getId()))
                .findFirst();

        int currentQty = existingItem.map(CartItem::getQuantity).orElse(0);
        int newTotalQty = currentQty + request.getQuantity();

        // Stock ceiling enforcement
        if (newTotalQty > availableStock) {
            throw new BusinessException(
                    ErrorCode.BAD_REQUEST_BOOK,
                    "Cannot add " + request.getQuantity() + " more. Only " + availableStock + " in stock (you already have " + currentQty + " in cart)."
            );
        }

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(newTotalQty);
        } else {
            CartItem newItem = CartItem.builder()
                    .book(book)
                    .quantity(request.getQuantity())
                    .build();
            cart.addCartItem(newItem);
        }

        return this.cartMapper.mapToResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponseDTO updateItemQuantity(String userEmail, String bookId, Integer quantity) {
        Cart cart = getOrCreateCart(userEmail);

        if (quantity == null || quantity <= 0) {
            return removeItem(userEmail, bookId);
        }

        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Item not found in cart"));

        int availableStock = item.getBook().getStockQuantity() != null ? item.getBook().getStockQuantity() : 0;
        if (quantity > availableStock) {
            throw new BusinessException(
                    ErrorCode.BAD_REQUEST_BOOK,
                    "Requested quantity (" + quantity + ") exceeds available stock (" + availableStock + ")."
            );
        }

        item.setQuantity(quantity);
        return this.cartMapper.mapToResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponseDTO removeItem(String userEmail, String bookId) {
        Cart cart = getOrCreateCart(userEmail);
        cart.getItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .ifPresent(cart::removeCartItem);
        return this.cartMapper.mapToResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clearCart(String userEmail) {
        Cart cart = getOrCreateCart(userEmail);
        new ArrayList<>(cart.getItems()).forEach(cart::removeCartItem);
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(String userEmail) {
        return cartRepository.findByUserEmailIgnoreCase(userEmail)
                .orElseGet(() -> {
                    User user = userRepository.findByEmailIgnoreCase(userEmail)
                            .orElseThrow(() -> new EntityNotFoundException("User not found"));
                    return cartRepository.save(Cart.builder().user(user).build());
                });
    }
}
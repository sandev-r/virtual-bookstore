package com.sandev.virtualbookstoreapp.cart.repository;

import com.sandev.virtualbookstoreapp.cart.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, String> {
    Optional<Cart> findByUserEmailIgnoreCase(String email);
}
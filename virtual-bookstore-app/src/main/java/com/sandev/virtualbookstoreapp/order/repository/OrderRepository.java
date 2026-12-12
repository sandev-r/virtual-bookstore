package com.sandev.virtualbookstoreapp.order.repository;

import com.sandev.virtualbookstoreapp.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String email);
}
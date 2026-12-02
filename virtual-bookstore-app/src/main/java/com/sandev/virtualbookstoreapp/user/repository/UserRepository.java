package com.sandev.virtualbookstoreapp.user.repository;

import com.sandev.virtualbookstoreapp.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByPhoneNumber(String phoneNumber);
}

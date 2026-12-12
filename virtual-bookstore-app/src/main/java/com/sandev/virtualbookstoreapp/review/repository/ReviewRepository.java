package com.sandev.virtualbookstoreapp.review.repository;

import com.sandev.virtualbookstoreapp.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, String> {

    List<Review> findByBookIdOrderByCreatedAtDesc(String bookId);

    Optional<Review> findByBookIdAndUserEmailIgnoreCase(String bookId, String email);

    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.book.id = :bookId")
    Double findAverageRatingByBookId(@Param("bookId") String bookId);
}
package com.sandev.virtualbookstoreapp.review.controller;

import com.sandev.virtualbookstoreapp.review.dto.request.ReviewRequestDTO;
import com.sandev.virtualbookstoreapp.review.dto.response.BookReviewSummaryDTO;
import com.sandev.virtualbookstoreapp.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequestMapping("/api/books/{bookId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<BookReviewSummaryDTO> getBookReviews(@PathVariable String bookId) {
        return ResponseEntity.ok(reviewService.getReviewsForBook(bookId));
    }

    @PostMapping
    public ResponseEntity<BookReviewSummaryDTO> submitBookReview(
            @PathVariable String bookId,
            Authentication authentication,
            @Valid @RequestBody ReviewRequestDTO request) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(reviewService.submitReview(bookId, authentication.getName(), request));
    }
}
package com.sandev.virtualbookstoreapp.review.service;

import com.sandev.virtualbookstoreapp.review.dto.request.ReviewRequestDTO;
import com.sandev.virtualbookstoreapp.review.dto.response.BookReviewSummaryDTO;

public interface ReviewService {
    BookReviewSummaryDTO getReviewsForBook(String bookId);
    BookReviewSummaryDTO submitReview(String bookId, String userEmail, ReviewRequestDTO request);
}
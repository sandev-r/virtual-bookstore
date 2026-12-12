package com.sandev.virtualbookstoreapp.review.impl;

import com.sandev.virtualbookstoreapp.book.entity.Book;
import com.sandev.virtualbookstoreapp.book.repository.BookRepository;
import com.sandev.virtualbookstoreapp.review.dto.request.ReviewRequestDTO;
import com.sandev.virtualbookstoreapp.review.dto.response.BookReviewSummaryDTO;
import com.sandev.virtualbookstoreapp.review.dto.response.ReviewResponseDTO;
import com.sandev.virtualbookstoreapp.review.entity.Review;
import com.sandev.virtualbookstoreapp.review.repository.ReviewRepository;
import com.sandev.virtualbookstoreapp.review.service.ReviewService;
import com.sandev.virtualbookstoreapp.user.entity.User;
import com.sandev.virtualbookstoreapp.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public BookReviewSummaryDTO getReviewsForBook(String bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new EntityNotFoundException("Book not found");
        }

        List<Review> reviews = reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId);
        Double rawAvg = reviewRepository.findAverageRatingByBookId(bookId);
        double roundedAvg = BigDecimal.valueOf(rawAvg != null ? rawAvg : 0.0)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();

        List<ReviewResponseDTO> reviewDTOs = reviews.stream()
                .map(r -> ReviewResponseDTO.builder()
                        .id(r.getId())
                        .reviewerName(r.getUser().getFirstName() + " " + r.getUser().getLastName())
                        .rating(r.getRating())
                        .comment(r.getComment())
                        .createdAt(r.getCreatedAt())
                        .build())
                .toList();

        return BookReviewSummaryDTO.builder()
                .bookId(bookId)
                .averageRating(roundedAvg)
                .totalReviews(reviewDTOs.size())
                .reviews(reviewDTOs)
                .build();
    }

    @Override
    @Transactional
    public BookReviewSummaryDTO submitReview(String bookId, String userEmail, ReviewRequestDTO request) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Review review = reviewRepository.findByBookIdAndUserEmailIgnoreCase(bookId, userEmail)
                .orElseGet(() -> Review.builder()
                        .book(book)
                        .user(user)
                        .build());

        review.setRating(request.getRating());
        review.setComment(request.getComment() != null ? request.getComment().trim() : "");
        reviewRepository.save(review);

        return getReviewsForBook(bookId);
    }
}
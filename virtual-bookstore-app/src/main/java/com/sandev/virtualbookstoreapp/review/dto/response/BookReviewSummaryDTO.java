package com.sandev.virtualbookstoreapp.review.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BookReviewSummaryDTO {
    private String bookId;
    private Double averageRating;
    private Integer totalReviews;
    private List<ReviewResponseDTO> reviews;
}
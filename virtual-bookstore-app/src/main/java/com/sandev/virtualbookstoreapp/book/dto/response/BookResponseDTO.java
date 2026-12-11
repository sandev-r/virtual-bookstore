package com.sandev.virtualbookstoreapp.book.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookResponseDTO {
    private String id;
    private String title;
    private String author;
    private String category;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private LocalDateTime createdDate;
}
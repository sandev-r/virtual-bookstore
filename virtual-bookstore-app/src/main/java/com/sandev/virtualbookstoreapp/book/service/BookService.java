package com.sandev.virtualbookstoreapp.book.service;

import com.sandev.virtualbookstoreapp.book.dto.request.BookRequestDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.BookResponseDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.PageResponseDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookService {

    // Pagination & Filtering
    PageResponseDTO<BookResponseDTO> getAllBooks(Pageable pageable);
    PageResponseDTO<BookResponseDTO> searchBooks(String keyword, String category, Double minPrice, Double maxPrice, Pageable pageable);

    // CRUD Operations
    BookResponseDTO getBookById(String id);
    BookResponseDTO addBook(BookRequestDTO requestDTO);
    BookResponseDTO updateBook(String id, BookRequestDTO requestDTO);
    BookResponseDTO updateStock(String id, Integer newQuantity);
    void deleteBook(String id);

    // Recommendations
    List<BookResponseDTO> getRecommendedBooks(String userEmail, int limit);
}
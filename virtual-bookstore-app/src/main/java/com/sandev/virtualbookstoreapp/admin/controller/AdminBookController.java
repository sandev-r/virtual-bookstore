package com.sandev.virtualbookstoreapp.admin.controller;

import com.sandev.virtualbookstoreapp.book.dto.request.BookRequestDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.BookResponseDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.PageResponseDTO;
import com.sandev.virtualbookstoreapp.book.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/books")
@RequiredArgsConstructor
public class AdminBookController {

    private final BookService bookService;

    // Example URL: /api/admin/books?page=0&size=20&sort=price,asc
    @GetMapping
    @PreAuthorize("hasAuthority('BOOK_READ')")
    public ResponseEntity<PageResponseDTO<BookResponseDTO>> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(bookService.getAllBooks(pageable));
    }

    // Example URL: /api/admin/books/search?category=Fiction&minPrice=10&maxPrice=50&page=0&size=10
    @GetMapping("/search")
    @PreAuthorize("hasAuthority('BOOK_READ')")
    public ResponseEntity<PageResponseDTO<BookResponseDTO>> searchBooks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(bookService.searchBooks(keyword, category, minPrice, maxPrice, pageable));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('BOOK_WRITE')")
    public ResponseEntity<BookResponseDTO> addBook(@Valid @RequestBody BookRequestDTO requestDTO) {
        return new ResponseEntity<>(bookService.addBook(requestDTO), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('BOOK_READ')")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable String id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('BOOK_WRITE')")
    public ResponseEntity<BookResponseDTO> updateBook(@PathVariable String id, @Valid @RequestBody BookRequestDTO requestDTO) {
        return ResponseEntity.ok(bookService.updateBook(id, requestDTO));
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAuthority('BOOK_WRITE')")
    public ResponseEntity<BookResponseDTO> updateStock(@PathVariable String id, @RequestParam Integer quantity) {
        return ResponseEntity.ok(bookService.updateStock(id, quantity));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('BOOK_DELETE')")
    public ResponseEntity<Void> deleteBook(@PathVariable String id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
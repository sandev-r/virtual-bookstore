package com.sandev.virtualbookstoreapp.book.impl;

import com.sandev.virtualbookstoreapp.book.dto.request.BookRequestDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.BookResponseDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.PageResponseDTO;
import com.sandev.virtualbookstoreapp.book.entity.Book;
import com.sandev.virtualbookstoreapp.book.mapper.BookMapper;
import com.sandev.virtualbookstoreapp.book.repository.BookRepository;
import com.sandev.virtualbookstoreapp.book.service.BookService;
import com.sandev.virtualbookstoreapp.exception.BusinessException;
import com.sandev.virtualbookstoreapp.order.entity.Order;
import com.sandev.virtualbookstoreapp.order.entity.OrderItem;
import com.sandev.virtualbookstoreapp.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.sandev.virtualbookstoreapp.exception.ErrorCode.BOOK_NOT_FOUND;
import static com.sandev.virtualbookstoreapp.exception.ErrorCode.VALIDATION_FAILED;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final OrderRepository orderRepository;

    @Override
    public PageResponseDTO<BookResponseDTO> getAllBooks(Pageable pageable) {
        Page<Book> bookPage = bookRepository.findAll(pageable);
        return this.bookMapper.mapToPageResponse(bookPage);
    }

    @Override
    public PageResponseDTO<BookResponseDTO> searchBooks(String keyword, String category, Double minPrice, Double maxPrice, Pageable pageable) {
        Page<Book> bookPage = bookRepository.searchBooks(keyword, category, minPrice, maxPrice, pageable);
        return this.bookMapper.mapToPageResponse(bookPage);
    }

    @Override
    public BookResponseDTO getBookById(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BOOK_NOT_FOUND, id));
        return this.bookMapper.mapToDto(book);
    }
    @Override
    @Transactional
    public BookResponseDTO addBook(BookRequestDTO requestDTO) {
        Book book = this.bookMapper.mapToEntity(requestDTO);
        Book savedBook = bookRepository.save(book);
        return this.bookMapper.mapToDto(savedBook);
    }

    @Override
    @Transactional
    public BookResponseDTO updateBook(String id, BookRequestDTO requestDTO) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BOOK_NOT_FOUND, id));

        existingBook.setTitle(requestDTO.getTitle());
        existingBook.setAuthor(requestDTO.getAuthor());
        existingBook.setCategory(requestDTO.getCategory());
        existingBook.setDescription(requestDTO.getDescription());
        existingBook.setPrice(requestDTO.getPrice());
        existingBook.setStockQuantity(requestDTO.getStockQuantity());

        return this.bookMapper.mapToDto(bookRepository.save(existingBook));
    }

    @Override
    @Transactional
    public BookResponseDTO updateStock(String id, Integer newQuantity) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BOOK_NOT_FOUND, id));

        if (newQuantity < 0) {
            throw new BusinessException(VALIDATION_FAILED);
        }

        existingBook.setStockQuantity(newQuantity);
        return this.bookMapper.mapToDto(bookRepository.save(existingBook));
    }

    @Override
    @Transactional
    public void deleteBook(String id) {
        if (!bookRepository.existsById(id)) {
            throw new BusinessException(BOOK_NOT_FOUND, id);
        }
        bookRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getRecommendedBooks(String userEmail, int limit) {
        List<Order> userOrders = orderRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(userEmail);

        if (userOrders.isEmpty()) {
            return List.of();
        }

        Set<String> purchasedBookIds = new HashSet<>();
        Set<String> preferredCategories = new HashSet<>();

        for (Order order : userOrders) {
            if (order.getItems() == null) continue;
            for (OrderItem item : order.getItems()) {
                Book book = item.getBook();
                if (book != null) {
                    purchasedBookIds.add(book.getId());
                    if (book.getCategory() != null && !book.getCategory().isBlank()) {
                        preferredCategories.add(book.getCategory().trim().toLowerCase());
                    }
                }
            }
        }

        if (preferredCategories.isEmpty() || purchasedBookIds.isEmpty()) {
            return List.of();
        }

        Pageable pageable = PageRequest.of(0, limit);
        return bookRepository.findRecommendedBooks(preferredCategories, purchasedBookIds, pageable)
                .stream()
                .map(bookMapper::mapToDto) // or your existing Book -> BookResponseDTO mapper method
                .toList();
    }
}
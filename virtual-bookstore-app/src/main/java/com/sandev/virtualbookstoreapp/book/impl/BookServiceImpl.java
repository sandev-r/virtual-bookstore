package com.sandev.virtualbookstoreapp.book.impl;

import com.sandev.virtualbookstoreapp.book.dto.request.BookRequestDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.BookResponseDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.PageResponseDTO;
import com.sandev.virtualbookstoreapp.book.entity.Book;
import com.sandev.virtualbookstoreapp.book.mapper.BookMapper;
import com.sandev.virtualbookstoreapp.book.repository.BookRepository;
import com.sandev.virtualbookstoreapp.book.service.BookService;
import com.sandev.virtualbookstoreapp.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.sandev.virtualbookstoreapp.exception.ErrorCode.BOOK_NOT_FOUND;
import static com.sandev.virtualbookstoreapp.exception.ErrorCode.VALIDATION_FAILED;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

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
}
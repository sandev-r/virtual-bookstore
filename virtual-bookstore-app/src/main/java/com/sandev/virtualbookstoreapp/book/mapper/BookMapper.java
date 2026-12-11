package com.sandev.virtualbookstoreapp.book.mapper;

import com.sandev.virtualbookstoreapp.book.dto.request.BookRequestDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.BookResponseDTO;
import com.sandev.virtualbookstoreapp.book.dto.response.PageResponseDTO;
import com.sandev.virtualbookstoreapp.book.entity.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookMapper {
    public BookResponseDTO mapToDto(Book book) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setCategory(book.getCategory());
        dto.setDescription(book.getDescription());
        dto.setPrice(book.getPrice());
        dto.setStockQuantity(book.getStockQuantity());
        dto.setCreatedDate(book.getCreatedDate());
        return dto;
    }
    public Book mapToEntity(BookRequestDTO dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setCategory(dto.getCategory());
        book.setDescription(dto.getDescription());
        book.setPrice(dto.getPrice());
        book.setStockQuantity(dto.getStockQuantity());
        return book;
    }

    public PageResponseDTO<BookResponseDTO> mapToPageResponse(Page<Book> page) {
        PageResponseDTO<BookResponseDTO> response = new PageResponseDTO<>();
        response.setContent(page.getContent().stream().map(this::mapToDto).toList());
        response.setPageNumber(page.getNumber());
        response.setPageSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setFirst(page.isFirst());
        response.setLast(page.isLast());
        return response;
    }
}

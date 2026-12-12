package com.sandev.virtualbookstoreapp.book.repository;

import com.sandev.virtualbookstoreapp.book.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, String> {

    @Query("SELECT b FROM Book b WHERE " +
            "(:category IS NULL OR LOWER(b.category) = LOWER(CAST(:category AS string))) AND " +
            "(:minPrice IS NULL OR b.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR b.price <= :maxPrice) AND " +
            "(:keyword IS NULL OR " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')))")
    Page<Book> searchBooks(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            Pageable pageable
    );

    @Query("""
    SELECT b FROM Book b
    WHERE LOWER(b.category) IN :categories
      AND b.id NOT IN :purchasedBookIds
      AND b.stockQuantity > 0
    ORDER BY b.createdDate DESC
""")
    List<Book> findRecommendedBooks(
            @Param("categories") Collection<String> categories,
            @Param("purchasedBookIds") Collection<String> purchasedBookIds,
            Pageable pageable
    );
}
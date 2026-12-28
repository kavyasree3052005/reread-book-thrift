
package com.reread.catalog_service.repository;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.reread.catalog_service.entity.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Search books by title, author and genre
    @Query("""
        SELECT b FROM Book b
        WHERE (:search IS NULL OR
               LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(b.author) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:genre IS NULL OR LOWER(b.genre) = LOWER(:genre))
    """)
    List<Book> searchBooks(
        @Param("search") String search,
        @Param("genre") String genre
    );


    // Reserve a book for an order
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Book b
        SET b.status = 'RESERVED',
            b.reservedByOrder = :orderId,
            b.reservedUntil = :expiry
        WHERE b.id = :bookId
        AND (
            b.status = 'AVAILABLE'
            OR (b.status = 'RESERVED' AND b.reservedUntil <= :now)
        )
    """)
    int reserveBook(
        @Param("bookId") Long bookId,
        @Param("orderId") Long orderId,
        @Param("now") OffsetDateTime now,
        @Param("expiry") OffsetDateTime expiry
    );


    // Release a reserved book
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Book b
        SET b.status = 'AVAILABLE',
            b.reservedByOrder = NULL,
            b.reservedUntil = NULL
        WHERE b.id = :bookId
        AND b.status = 'RESERVED'
        AND b.reservedByOrder = :orderId
    """)
    int releaseBook(
        @Param("bookId") Long bookId,
        @Param("orderId") Long orderId
    );


    // Mark a reserved book as sold
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Book b
        SET b.status = 'SOLD',
            b.reservedByOrder = NULL,
            b.reservedUntil = NULL
        WHERE b.id = :bookId
        AND b.status = 'RESERVED'
        AND b.reservedByOrder = :orderId
        AND b.reservedUntil > :now
    """)
    int markBookAsSold(
        @Param("bookId") Long bookId,
        @Param("orderId") Long orderId,
        @Param("now") OffsetDateTime now
    );

}

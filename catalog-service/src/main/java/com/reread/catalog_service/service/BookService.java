
package com.reread.catalog_service.service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.reread.catalog_service.entity.Book;
import com.reread.catalog_service.repository.BookRepository;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Add a new book
    public Book addBook(Book book) {

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Book title is required"
            );
        }

        if (book.getPrice() == null || book.getPrice().signum() <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Valid book price is required"
            );
        }

        book.setId(null);
        book.setStatus("AVAILABLE");
        book.setReservedByOrder(null);
        book.setReservedUntil(null);

        return bookRepository.save(book);
    }


    // Get all books with optional search and genre filters
    @Transactional(readOnly = true)
    public List<Book> getBooks(String search, String genre) {

        if (search != null && search.isBlank()) {
            search = null;
        }

        if (genre != null && genre.isBlank()) {
            genre = null;
        }

        return bookRepository.searchBooks(search, genre);
    }


    // Get a book by ID
    @Transactional(readOnly = true)
    public Book getBookById(Long id) {

        return bookRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Book not found with ID: " + id
            ));
    }


    // Reserve a book for 10 minutes
    @Transactional
    public void reserveBook(Long bookId, Long orderId) {

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime expiry = now.plus(Duration.ofMinutes(10));

        int updated = bookRepository.reserveBook(
            bookId,
            orderId,
            now,
            expiry
        );

        if (updated == 0) {

            if (!bookRepository.existsById(bookId)) {
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found with ID: " + bookId
                );
            }

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Book is already reserved or sold"
            );
        }
    }


    // Release a reserved book
    @Transactional
    public void releaseBook(Long bookId, Long orderId) {

        int updated = bookRepository.releaseBook(
            bookId,
            orderId
        );

        if (updated == 0) {

            if (!bookRepository.existsById(bookId)) {
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found with ID: " + bookId
                );
            }

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Book is not reserved by this order"
            );
        }
    }


    // Mark a reserved book as sold
    @Transactional
    public void markBookAsSold(Long bookId, Long orderId) {

        int updated = bookRepository.markBookAsSold(
            bookId,
            orderId,
            OffsetDateTime.now()
        );

        if (updated == 0) {

            if (!bookRepository.existsById(bookId)) {
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found with ID: " + bookId
                );
            }

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "This order does not own the reservation or the reservation has expired"
            );
        }
    }
}

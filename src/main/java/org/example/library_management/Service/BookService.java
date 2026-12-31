package org.example.library_management.Service;

import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Entity.Book;

import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Exception.DuplicateISBNException;
import org.example.library_management.Exception.HasLoansException;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Specification.BookSpecification;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * Service class responsible for managing book-related operations.
 * This class provides methods to perform CRUD operations and retrieve books based on various criteria.
 * Uses a repository layer to interact with the underlying data store.
 * All transactional boundaries are handled within the service.
 */
@Slf4j
@Service
public class BookService {
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    private BookResponseDTO maptoBookResponseDTO(Book book) {
        return new BookResponseDTO(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getPublishedYear(), book.isAvailable(), book.getCreatedAt());
    }

    public BookService(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }


    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAllBooks(Pageable pageable) {
        log.debug("Getting all books pageable={}", pageable);
        Page<BookResponseDTO> result = bookRepository.findAll(pageable).map(this::maptoBookResponseDTO);
        log.debug("Got all books: totalElements={}, totalPages={}", result.getTotalElements(), result.getTotalPages());
        return result;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponseDTO addBook(BookRequestDTO newBook) {
        log.debug("Adding book request isbn='{}', title='{}', author='{}', year={}",
                newBook.getIsbn(), newBook.getTitle(), newBook.getAuthor(), newBook.getPublishedYear());

        if (bookRepository.existsByIsbn(newBook.getIsbn())) {
            log.warn("Add book rejected: duplicate isbn='{}'", newBook.getIsbn());
            throw new DuplicateISBNException(newBook.getIsbn());
        }

        Book book = new Book();
        book.setIsbn(newBook.getIsbn());
        book.setAuthor(newBook.getAuthor());
        book.setPublishedYear(newBook.getPublishedYear());
        book.setTitle(newBook.getTitle());
        book.setAvailable(true);
        book.setCreatedAt(LocalDateTime.now());

        Book finalBook = bookRepository.save(book);
        log.debug("Book added successfully bookId={}, isbn='{}'", finalBook.getId(), finalBook.getIsbn());

        return maptoBookResponseDTO(finalBook);
    }

    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(long id) {
        log.debug("Getting book by id={}", id);
        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        log.debug("Book found id={}, isbn='{}'", book.getId(), book.getIsbn());
        return maptoBookResponseDTO(book);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponseDTO updateBook(long id, BookRequestDTO updateBook) {
        log.debug("Updating book id={} with isbn='{}', title='{}', author='{}', year={}",
                id, updateBook.getIsbn(), updateBook.getTitle(), updateBook.getAuthor(), updateBook.getPublishedYear());

        if (bookRepository.existsByIsbnAndIdNot(updateBook.getIsbn(),id)) {
            log.warn("Update book rejected: duplicate isbn='{}' (bookId={})", updateBook.getIsbn(), id);
            throw new DuplicateISBNException(updateBook.getIsbn());
        }

        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.setIsbn(updateBook.getIsbn());
        book.setAuthor(updateBook.getAuthor());
        book.setPublishedYear(updateBook.getPublishedYear());
        book.setTitle(updateBook.getTitle());
        bookRepository.save(book);

        log.debug("Book updated successfully id={}, isbn='{}'", book.getId(), book.getIsbn());
        return maptoBookResponseDTO(book);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteBook(long id) {
        log.debug("Deleting book id={}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        // Loans point at the book, so deleting it would break the loan history
        if (loanRepository.existsByBookId(id)) {
            log.warn("Delete book rejected: book id={} has loans", id);
            throw new HasLoansException("Book with id " + id + " cannot be deleted because it has loans");
        }

        bookRepository.delete(book);
        log.debug("Book deleted successfully id={}, isbn='{}'", book.getId(), book.getIsbn());
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> findByStartsWith(String word, Pageable pageable) {
        log.debug("Finding books title startsWith='{}', pageable={}", word, pageable);
        Page<BookResponseDTO> result = bookRepository.findByTitleStartsWithIgnoreCase(word, pageable).map(this::maptoBookResponseDTO);
        log.debug("Found books startsWith='{}': totalElements={}, totalPages={}", word, result.getTotalElements(), result.getTotalPages());
        return result;
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> search(String author, String title, Boolean isAvailable, Integer year, Pageable pageable) {
        log.debug("Searching books author='{}', title='{}', available={}, year={}, pageable={}",
                author, title, isAvailable, year, pageable);

        List<Specification<Book>> specifications = new ArrayList<>();

        if (author != null && !author.isBlank()) {
            specifications.add(BookSpecification.findByAuthor(author));
        }

        if (title != null && !title.isBlank()) {
            specifications.add(BookSpecification.findByTitleContains(title));
        }

        if (isAvailable != null) {
            specifications.add(BookSpecification.isAvailable(isAvailable));
        }

        if (year != null) {
            specifications.add(BookSpecification.findByPublishedYear(year));
        }
        Specification<Book> spec = Specification.allOf(specifications);

        Page<BookResponseDTO> result = bookRepository.findAll(spec, pageable).map(this::maptoBookResponseDTO);
        log.debug("Search completed: totalElements={}, totalPages={}", result.getTotalElements(), result.getTotalPages());
        return result;
    }
}

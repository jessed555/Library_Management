package org.example.library_management.Service;

import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Entity.Book;

import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Exception.DuplicateISBNException;
import org.example.library_management.Repository.BookRepository;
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
@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookResponseDTO maptoBookResponseDTO(Book book) {
        return new BookResponseDTO(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getPublishedYear(), book.isAvailable(), book.getCreatedAt());
    }

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }


    @Transactional(readOnly = true)
    public Page<BookResponseDTO> findByAuthor(String author, Pageable pageable) {
        return bookRepository.findByAuthor(author, pageable).map(this::maptoBookResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::maptoBookResponseDTO);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponseDTO addBook(BookRequestDTO newBook) {
        if (bookRepository.existsByIsbn(newBook.getIsbn())) throw new DuplicateISBNException(newBook.getIsbn());
        Book book = new Book();
        book.setIsbn(newBook.getIsbn());
        book.setAuthor(newBook.getAuthor());
        book.setPublishedYear(newBook.getPublished_year());
        book.setTitle(newBook.getTitle());
        book.setAvailable(true);
        book.setCreatedAt(LocalDateTime.now());
        Book finalBook = bookRepository.save(book);
        return maptoBookResponseDTO(finalBook);
    }

    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(long id) {
        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        return maptoBookResponseDTO(book);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public BookResponseDTO updateBook(long id, BookRequestDTO updateBook) {
        if (bookRepository.existsByIsbn(updateBook.getIsbn())) throw new DuplicateISBNException(updateBook.getIsbn());
        Book book = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        book.setIsbn(updateBook.getIsbn());
        book.setAuthor(updateBook.getAuthor());
        book.setPublishedYear(updateBook.getPublished_year());
        book.setTitle(updateBook.getTitle());
        bookRepository.save(book);
        return maptoBookResponseDTO(book);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteBook(long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        bookRepository.delete(book);
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getByYear(int year, Pageable pageable) {
        return bookRepository.findByPublishedYear(year, pageable).map(this::maptoBookResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAllAvailable(Pageable pageable) {
        return bookRepository.findAllByAvailableIsTrue(pageable).map(this::maptoBookResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> findByStartsWith(String word, Pageable pageable) {
        return bookRepository.findByTitleStartsWith(word, pageable).map(this::maptoBookResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<BookResponseDTO> search(String author, String title, Boolean isAvailable, Integer year, Pageable pageable) {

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

        return bookRepository.findAll(spec, pageable).map(this::maptoBookResponseDTO);
    }
}

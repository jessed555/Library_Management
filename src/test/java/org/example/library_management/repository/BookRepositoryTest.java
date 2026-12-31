package org.example.library_management.repository;

import org.example.library_management.Config.PostgresTestConfig;
import org.example.library_management.Entity.Book;
import org.example.library_management.Repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(PostgresTestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    private Book saved;

    private Book newBook(String title, String isbn) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor("Test Author");
        book.setIsbn(isbn);
        book.setPublishedYear(2002);
        book.setCreatedAt(LocalDateTime.now());
        book.setAvailable(true);
        return book;
    }

    @BeforeEach
    void setUp() {
        saved = bookRepository.save(newBook("The Hobbit", "0123456789"));
    }

    @ParameterizedTest
    @CsvSource({"The,1", "the hob,1", "THE HOBBIT,1", "Hobbit,0", "The Hobbits,0"})
    void findByTitleStartsWith_matchesOnlyTheStartAndIgnoresCase(String start, int expected) {
        assertEquals(expected, bookRepository.findByTitleStartsWithIgnoreCase(start, PageRequest.of(0, 10)).getTotalElements());
    }

    @Test
    void existsByIsbn() {
        assertTrue(bookRepository.existsByIsbn("0123456789"));
        assertFalse(bookRepository.existsByIsbn("9999999999"));
    }

    @Test
    void existsByIsbnAndIdNot_ignoresTheBookItself() {
        Book other = bookRepository.save(newBook("Other", "1111111111"));

        assertFalse(bookRepository.existsByIsbnAndIdNot("0123456789", saved.getId()));
        assertTrue(bookRepository.existsByIsbnAndIdNot("0123456789", other.getId()));
    }

    @Test
    void databaseRefusesDuplicateIsbn() {
        assertThrows(DataIntegrityViolationException.class,
                () -> bookRepository.saveAndFlush(newBook("Copy", "0123456789")));
    }

    @Test
    void versionGoesUpWhenABookChanges() {
        long before = saved.getVersion();
        saved.setAvailable(false);
        bookRepository.saveAndFlush(saved);
        assertEquals(before + 1, saved.getVersion());
    }
}

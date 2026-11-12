package org.example.library_management.repository;

import org.example.library_management.Entity.Book;
import org.example.library_management.Repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("library_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private BookRepository bookRepository;

    private Book getBook() {
        Book book = new Book();
        book.setIsbn("0123456789");
        book.setAuthor("Test Author");
        book.setPublishedYear(2002);
        book.setTitle("Test Title");
        book.setCreatedAt(LocalDateTime.now());
        book.setAvailable(true);
        return book;
    }

    @Test
    void findByAuthor_shouldReturnMatchingBooks() {
        Book book = getBook();
        bookRepository.save(book);

        Pageable pageable = PageRequest.of(0, 10);

        Page<Book> books =
                bookRepository.findByAuthor("Test Author", pageable);

        assertEquals(1, books.getContent().size());
        assertEquals("Test Author", books.getContent().getFirst().getAuthor());
        assertEquals("Test Title", books.getContent().getFirst().getTitle());
    }
    @Test
    void findByPublishedYear_shouldReturnMatchingBooks(){
        Book book= getBook();
        bookRepository.save(book);

        Pageable pageable = PageRequest.of(0,10);
        Page<Book> books = bookRepository.findByPublishedYear(2002,pageable);
        assertEquals(1, books.getContent().size());
        assertEquals("Test Author", books.getContent().getFirst().getAuthor());
        assertEquals("Test Title", books.getContent().getFirst().getTitle());
    }

    @Test
    void findByTitleStartsWith(){
        Book book =getBook();
        bookRepository.save(book);
        Pageable pageable = PageRequest.of(0,10);
        Page<Book> books = bookRepository.findByTitleStartsWith("Tes",pageable);
        assertEquals(1, books.getContent().size());
        assertEquals("Test Author", books.getContent().getFirst().getAuthor());
        assertEquals("Test Title", books.getContent().getFirst().getTitle());
    }

    @Test
    void noMatchingAuthor(){
        Book book=getBook();
        bookRepository.save(book);
        Pageable pageable = PageRequest.of(0,10);
        Page<Book> books = bookRepository.findByAuthor("Test Autho",pageable);
        assertEquals(0,books.getContent().size());
    }
}

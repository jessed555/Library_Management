package org.example.library_management.Specifications;

import org.example.library_management.Config.PostgresTestConfig;
import org.example.library_management.Entity.Book;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Specification.BookSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import(PostgresTestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookSpecificationTest {

    @Autowired
    private BookRepository bookRepository;

    private void saveBook(String title, String author, int year, boolean available, String isbn) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublishedYear(year);
        book.setAvailable(available);
        book.setIsbn(isbn);
        book.setCreatedAt(LocalDateTime.now());
        bookRepository.save(book);
    }

    private Set<String> titles(Specification<Book> specification) {
        return bookRepository.findAll(specification).stream().map(Book::getTitle).collect(Collectors.toSet());
    }

    @BeforeEach
    void setUp() {
        saveBook("The Hobbit", "J.R.R. Tolkien", 1937, true, "1111111111");
        saveBook("The Silmarillion", "J.R.R. Tolkien", 1977, false, "2222222222");
        saveBook("Clean Code", "Robert Martin", 2008, true, "3333333333");
    }

    @Test
    void authorContains_ignoresCase() {
        assertEquals(Set.of("The Hobbit", "The Silmarillion"), titles(BookSpecification.findByAuthor("tolkien")));
        assertEquals(Set.of("Clean Code"), titles(BookSpecification.findByAuthor("ROBERT")));
        assertEquals(Set.of(), titles(BookSpecification.findByAuthor("Rowling")));
    }

    @Test
    void titleContains_ignoresCase() {
        assertEquals(Set.of("The Hobbit"), titles(BookSpecification.findByTitleContains("hOBB")));
        assertEquals(Set.of("The Hobbit", "The Silmarillion"), titles(BookSpecification.findByTitleContains("the")));
    }

    @Test
    void availableTrueAndFalse() {
        assertEquals(Set.of("The Hobbit", "Clean Code"), titles(BookSpecification.isAvailable(true)));
        assertEquals(Set.of("The Silmarillion"), titles(BookSpecification.isAvailable(false)));
    }

    @Test
    void publishedYear() {
        assertEquals(Set.of("Clean Code"), titles(BookSpecification.findByPublishedYear(2008)));
    }

    @Test
    void combinedFiltersMustAllMatch() {
        assertEquals(Set.of("The Hobbit"), titles(Specification.allOf(
                BookSpecification.findByAuthor("tolkien"), BookSpecification.isAvailable(true))));
        assertEquals(Set.of(), titles(Specification.allOf(
                BookSpecification.findByAuthor("tolkien"), BookSpecification.findByPublishedYear(2008))));
    }
}

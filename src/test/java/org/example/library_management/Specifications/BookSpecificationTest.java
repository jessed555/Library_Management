/*
package org.example.library_management.Specifications;


import org.example.library_management.Entity.Book;
import org.example.library_management.Repository.BookRepository;
import static org.junit.jupiter.api.Assertions.*;
import org.example.library_management.Specification.BookSpecification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

*/
/**
 *  Author contains
 *  Title contains
 *  Available = true
 *  Available = false
 *  Published year
 *  Multiple specifications combined with AND
 *//*

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class BookSpecificationTest {

    @Autowired
    BookRepository bookRepository;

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
    void findByAuthor_shouldReturnBooksContainingAuthorText(){
        Book book= getBook();
        bookRepository.save(book);
        Book book2 = getBook();
        book2.setAuthor("Test Auth");
        book2.setIsbn("1234567890");
        bookRepository.save(book2);
        Specification<Book> specification = Specification.where(BookSpecification.findByAuthor(""));
        List<Book> books = bookRepository.findAll(specification);
        books.forEach(booka -> System.out.println(booka.getAuthor()));
        assertEquals(1, books.size());
        assertEquals("Test Author",books.getFirst().getAuthor());
    }


}
*/

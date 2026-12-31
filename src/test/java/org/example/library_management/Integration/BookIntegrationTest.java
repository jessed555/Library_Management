package org.example.library_management.Integration;

import org.example.library_management.Config.Role;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Entity.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookIntegrationTest extends ApiIntegrationTest {

    private static final String HOBBIT = """
            {"title": "The Hobbit", "author": "J.R.R. Tolkien", "isbn": "9780547928227", "publishedYear": 1937}
            """;

    private String admin;

    @BeforeEach
    void logIn() {
        admin = tokenFor(saveUser("admin@test.com", Role.ADMIN));
    }

    @Test
    void createReadUpdateDelete() {
        Long id = post("/books", admin, HOBBIT).expectStatus().isCreated()
                .expectBody(BookResponseDTO.class).returnResult().getResponseBody().getId();

        get("/books/" + id, admin).expectStatus().isOk().expectBody()
                .jsonPath("$.title").isEqualTo("The Hobbit")
                .jsonPath("$.author").isEqualTo("J.R.R. Tolkien")
                .jsonPath("$.isbn").isEqualTo("9780547928227")
                .jsonPath("$.publishedYear").isEqualTo(1937)
                .jsonPath("$.available").isEqualTo(true);

        put("/books/" + id, admin, HOBBIT.replace("1937", "1951")).expectStatus().isOk();
        assertEquals(1951, bookRepository.findById(id).orElseThrow().getPublishedYear());

        delete("/books/" + id, admin).expectStatus().isNoContent();
        get("/books/" + id, admin).expectStatus().isNotFound();
    }

    @Test
    void duplicateIsbn_returns409() {
        post("/books", admin, HOBBIT).expectStatus().isCreated();
        post("/books", admin, HOBBIT).expectStatus().isEqualTo(409);

        Book other = saveBook("Other Book");
        put("/books/" + other.getId(), admin, HOBBIT).expectStatus().isEqualTo(409);
        assertEquals(2, bookRepository.count());
    }

    @Test
    void updateOrDeleteMissingBook_returns404() {
        put("/books/999999", admin, HOBBIT).expectStatus().isNotFound();
        delete("/books/999999", admin).expectStatus().isNotFound();
    }

    @Test
    void deleteBookThatHasLoans_returns409AndKeepsIt() {
        Book book = saveBook("Borrowed Once");
        saveReturnedLoan(userRepository.findByEmail("admin@test.com"), book);

        delete("/books/" + book.getId(), admin).expectStatus().isEqualTo(409);

        assertTrue(bookRepository.existsById(book.getId()));
    }

    @Test
    void searchIgnoresCaseAndCombinesFilters() {
        saveBook("Clean Code");
        saveBook("Clean Architecture");

        get("/books/search?title=clean", admin).expectStatus().isOk().expectBody()
                .jsonPath("$.totalElements").isEqualTo(2);
        get("/books/search?title=CODE&author=test author&available=true&year=2000", admin).expectStatus().isOk()
                .expectBody()
                .jsonPath("$.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].title").isEqualTo("Clean Code");
        get("/books/search?title=clean&available=false", admin).expectStatus().isOk().expectBody()
                .jsonPath("$.totalElements").isEqualTo(0);
    }

    @Test
    void listIsPagedAndSorted() {
        saveBook("Book B");
        saveBook("Book C");
        saveBook("Book A");

        get("/books?page=0&size=2&sort=title", admin).expectStatus().isOk().expectBody()
                .jsonPath("$.totalElements").isEqualTo(3)
                .jsonPath("$.totalPages").isEqualTo(2)
                .jsonPath("$.content.length()").isEqualTo(2)
                .jsonPath("$.content[0].title").isEqualTo("Book A")
                .jsonPath("$.content[1].title").isEqualTo("Book B");
    }
}

package org.example.library_management.Controller;

import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Exception.DuplicateISBNException;
import org.example.library_management.Exception.HasLoansException;
import org.example.library_management.Filter.JwtAuthenticationFilter;
import org.example.library_management.Service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

    private static final String VALID_BOOK = """
            {"title": "Test Title", "author": "Test Author", "isbn": "1234567890", "publishedYear": 2002}
            """;

    @MockitoBean
    private BookService bookService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    private MockMvc mockMvc;

    private BookResponseDTO book(Long id, String title) {
        return new BookResponseDTO(id, title, "Test Author", "1234567890", 2002, true, LocalDateTime.now());
    }

    @Test
    void getBook_returnsEveryField() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(book(1L, "Test Title"));

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Title"))
                .andExpect(jsonPath("$.author").value("Test Author"))
                .andExpect(jsonPath("$.isbn").value("1234567890"))
                .andExpect(jsonPath("$.publishedYear").value(2002))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void getBook_notFound_returns404() throws Exception {
        when(bookService.getBookById(1L)).thenThrow(new BookNotFoundException(1L));
        mockMvc.perform(get("/books/1")).andExpect(status().isNotFound());
    }

    @Test
    void getAllBooks_passesPagingToTheServiceAndReturnsPage() throws Exception {
        when(bookService.getAllBooks(any(Pageable.class))).thenReturn(
                new PageImpl<>(List.of(book(3L, "Third"), book(4L, "Fourth")), PageRequest.of(1, 2), 5));

        mockMvc.perform(get("/books").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Third"))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));

        verify(bookService).getAllBooks(PageRequest.of(1, 2));
    }

    @Test
    void addBook_returns201AndPassesTheRequestOn() throws Exception {
        when(bookService.addBook(any(BookRequestDTO.class))).thenReturn(book(1L, "Test Title"));

        mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(VALID_BOOK))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<BookRequestDTO> request = ArgumentCaptor.forClass(BookRequestDTO.class);
        verify(bookService).addBook(request.capture());
        assertEquals("Test Title", request.getValue().getTitle());
        assertEquals("Test Author", request.getValue().getAuthor());
        assertEquals("1234567890", request.getValue().getIsbn());
        assertEquals(2002, request.getValue().getPublishedYear());
    }

    @ParameterizedTest(name = "invalid {0}")
    @CsvSource({
            "title,         '',         Test Author, 1234567890,     2002",
            "title,         ab,         Test Author, 1234567890,     2002",
            "author,        Test Title, '',          1234567890,     2002",
            "isbn,          Test Title, Test Author, 123456789,      2002",
            "isbn,          Test Title, Test Author, 12345678901234, 2002",
            "publishedYear, Test Title, Test Author, 1234567890,     0",
            "publishedYear, Test Title, Test Author, 1234567890,     2201",
    })
    void addAndUpdateBook_invalidField_return400NamingTheField(
            String field, String title, String author, String isbn, int year) throws Exception {
        String json = """
                {"title": "%s", "author": "%s", "isbn": "%s", "publishedYear": %d}
                """.formatted(title, author, isbn, year);

        mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$." + field).exists());
        mockMvc.perform(put("/books/1").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$." + field).exists());

        verifyNoInteractions(bookService);
    }

    @Test
    void addBook_duplicateIsbn_returns409() throws Exception {
        when(bookService.addBook(any(BookRequestDTO.class))).thenThrow(new DuplicateISBNException("1234567890"));

        mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(VALID_BOOK))
                .andExpect(status().isConflict());
    }

    @Test
    void updateBook_returns200() throws Exception {
        when(bookService.updateBook(eq(1L), any(BookRequestDTO.class))).thenReturn(book(1L, "Test Title"));

        mockMvc.perform(put("/books/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BOOK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Title"));
    }

    @Test
    void deleteBook_returns204() throws Exception {
        mockMvc.perform(delete("/books/1")).andExpect(status().isNoContent());
        verify(bookService).deleteBook(1L);
    }

    @Test
    void deleteBook_withLoans_returns409() throws Exception {
        doThrow(new HasLoansException("has loans")).when(bookService).deleteBook(1L);
        mockMvc.perform(delete("/books/1")).andExpect(status().isConflict());
    }

    @Test
    void search_passesEveryFilterToTheService() throws Exception {
        when(bookService.search(any(), any(), any(), any(), any())).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/books/search")
                        .param("author", "an author")
                        .param("title", "a title")
                        .param("available", "true")
                        .param("year", "2002")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(bookService).search("an author", "a title", true, 2002, PageRequest.of(0, 10));
    }

    @Test
    void search_filtersAreOptional() throws Exception {
        when(bookService.search(any(), any(), any(), any(), any())).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/books/search")).andExpect(status().isOk());

        verify(bookService).search(isNull(), isNull(), isNull(), isNull(), any(Pageable.class));
    }
}

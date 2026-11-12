package org.example.library_management.Controller;

import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;


import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Filter.JwtAuthenticationFilter;
import org.example.library_management.Service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
public class BookControllerTest {

    @MockitoBean
    private BookService bookService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    private MockMvc mockMvc;

    private BookRequestDTO getRequestBook() {
        return new BookRequestDTO("Test Title", "Test Author", "0123456789", 2002);
    }

    private BookResponseDTO getResponseBook() {
        return new BookResponseDTO(1L, "Test Title", "Test Author", "0123456789", 2002, true, LocalDateTime.now());

    }

    @Test
    void getBook_ShouldReturn200() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(getResponseBook());
        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Title"))
                .andExpect(jsonPath("$.author").value("Test Author"));
    }

    @Test
    void getBook_shouldReturn404() throws Exception {
        when(bookService.getBookById(1L)).thenThrow(new BookNotFoundException(1L));
        mockMvc.perform(get("/books/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllBooks_shouldReturn200() throws Exception {

        List<BookResponseDTO> books = new ArrayList<>();
        books.add(getResponseBook());
        BookResponseDTO book2 = getResponseBook();
        book2.setId(2L);
        book2.setAuthor("Test Author2");
        book2.setTitle("Test Title2");
        book2.setIsbn("12345567890");
        books.add(book2);
        Page<BookResponseDTO> bookPage = new PageImpl<>(books, PageRequest.of(0, 2), 5);
        when(bookService.getAllBooks(any(Pageable.class))).thenReturn(bookPage);
        mockMvc.perform(get("/books/getAll?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Test Title"))
                .andExpect(jsonPath("$.content[1].title").value("Test Title2"))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void addBook_shouldReturn200() throws Exception {
        when(bookService.addBook(any(BookRequestDTO.class)))
                .thenReturn(getResponseBook());

        mockMvc.perform(
                        post("/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "title": "Test Title",
                                                "author": "Test Author",
                                                "isbn": "1234567890",
                                                "published_year": 2002
                                            }
                                        """)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Test Author"))
                .andExpect(jsonPath("$.title").value("Test Title"));
    }

    @Test
    void addBook_invalidTitle_shouldReturn400() throws Exception {
        mockMvc.perform(
                        post("/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "title": "",
                                                "author": "Test Author",
                                                "isbn": "1234567890",
                                                "published_year": 2002
                                            }
                                        """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void addBook_invalidIsbn_shouldReturn400() throws Exception {
        mockMvc.perform(
                        post("/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "title": "Test Author",
                                                "author": "Test Author",
                                                "isbn": "",
                                                "published_year": 2002
                                            }
                                        """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void addBook_invalidYear_shouldReturn400() throws Exception {
        mockMvc.perform(
                        post("/books")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                            {
                                                "title": "Test Author",
                                                "author": "Test Author",
                                                "isbn": "1234567890",
                                                "published_year":0000
                                            }
                                        """)
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateBook_shouldReturn200() throws Exception {
        when(bookService.updateBook(eq(1L), any(BookRequestDTO.class)))
                .thenReturn(getResponseBook());

        mockMvc.perform(put("/books/1").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                        "title": "Test Title",
                                        "author": "Test Author",
                                        "isbn": "1234567890",
                                        "published_year":2002
                                    }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Title"));
    }

    @Test
    void deleteBook_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/books/1")).andExpect(status().isNoContent());
    }

    @Test
    void search_shouldAcceptFilters() throws Exception {
        List<BookResponseDTO> books = new ArrayList<>();
        books.add(getResponseBook());
        BookResponseDTO book2 = getResponseBook();
        book2.setId(2L);
        book2.setAuthor("Test Author2");
        book2.setTitle("Test Title2");
        book2.setIsbn("12345567890");
        books.add(book2);
        Page<BookResponseDTO> bookPage = new PageImpl<>(books, PageRequest.of(0, 2), 5);
        when(bookService.search(
                eq("2"),
                eq("2"),
                eq(true),
                eq(2002),
                any(Pageable.class)
        )).thenReturn(bookPage);
        mockMvc.perform(get("/books/search")
                        .param("author", "2")
                        .param("title", "2")
                        .param("available", "true")
                        .param("year", "2002")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Test Title"))
                .andExpect(jsonPath("$.content[1].title").value("Test Title2"))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

}

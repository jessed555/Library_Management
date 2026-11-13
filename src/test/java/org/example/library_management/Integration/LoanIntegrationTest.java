package org.example.library_management.Integration;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.example.library_management.Config.Role;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Testcontainers
class LoanIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("library_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    private final ObjectMapper objectMapper = new  ObjectMapper();

    private User testUser;
    private Book testBook;

    @BeforeEach
    void setUp() {

        testUser = new User();
        testUser.setName("Loan Test User");
        testUser.setEmail("loan-" + UUID.randomUUID() + "@test.com");
        testUser.setPassword("test-password");
        testUser.setRole(Role.USER);
        testUser.setCreatedAt(LocalDateTime.now());

        testUser = userRepository.save(testUser);

        testBook = new Book();
        testBook.setTitle("Integration Test Book");
        testBook.setAuthor("Test Author");
        testBook.setIsbn("978" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10));        testBook.setPublishedYear(2022);
        testBook.setAvailable(true);
        testBook.setCreatedAt(LocalDateTime.now());

        testBook = bookRepository.save(testBook);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        testUser,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void borrowBook_success() throws Exception {

        MvcResult result = mockMvc.perform(post("/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "book_id": %d
                            }
                            """.formatted(testBook.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookId").value(testBook.getId()))
                .andExpect(jsonPath("$.userId").value(testUser.getId()))
                .andExpect(jsonPath("$.returned").value(false))
                .andReturn();

        long loanId = objectMapper
                .readTree(result.getResponse().getContentAsString())
                .get("id").asLong();

        Loan savedLoan = loanRepository.findById(loanId).orElseThrow();
        Book savedBook = bookRepository.findById(testBook.getId()).orElseThrow();

        assertEquals(testUser.getId(), savedLoan.getUser().getId());
        assertEquals(testBook.getId(), savedLoan.getBook().getId());
        assertNotNull(savedLoan.getBorrowedAt());
        assertFalse(savedLoan.isReturned());
        assertFalse(savedBook.isAvailable());
    }

    @Test
    void returnBook_success() throws Exception {

        var result = mockMvc.perform(post("/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "book_id": %d
                            }
                            """.formatted(testBook.getId())))
                .andExpect(status().isCreated())
                .andReturn();

        long loanId = objectMapper
                .readTree(result.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(put("/loans/return/" + loanId))
                .andExpect(status().isNoContent());

        Loan returnedLoan = loanRepository.findById(loanId).orElseThrow();
        Book returnedBook = bookRepository.findById(testBook.getId()).orElseThrow();

        assertTrue(returnedLoan.isReturned());
        assertNotNull(returnedLoan.getReturnedAt());
        assertTrue(returnedBook.isAvailable());
    }

    @Test
    void viewMyLoans_success() throws Exception {

        mockMvc.perform(post("/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "book_id": %d
                            }
                            """.formatted(testBook.getId())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/loans/viewMyLoans")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].userId").value(testUser.getId()))
                .andExpect(jsonPath("$.content[0].bookId").value(testBook.getId()))
                .andExpect(jsonPath("$.content[0].returned").value(false));
    }
}

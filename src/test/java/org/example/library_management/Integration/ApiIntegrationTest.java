package org.example.library_management.Integration;

import org.example.library_management.Config.PostgresTestConfig;
import org.example.library_management.Config.Role;
import org.example.library_management.DTO.LoginResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Starts the real server on a random port and talks to it over HTTP with real JWTs.
 * MockMvc is not used here because it skips the forward to /error, which hid the "everything is a 401" bug.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfig.class)
public abstract class ApiIntegrationTest {

    protected static final String PASSWORD = "password1";
    private static final AtomicInteger NEXT_ISBN = new AtomicInteger();

    @LocalServerPort
    private int port;
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected BookRepository bookRepository;
    @Autowired
    protected LoanRepository loanRepository;
    @Autowired
    protected PasswordEncoder passwordEncoder;

    private RestTestClient client;

    @BeforeEach
    void cleanDatabaseAndConnect() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        userRepository.deleteAll();
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    /** Sends a request. Pass null for token to send no token, and null for json to send no body. */
    protected RestTestClient.ResponseSpec send(HttpMethod method, String path, String token, String json) {
        RestTestClient.RequestBodySpec request = client.method(method).uri(path);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).body(json);
        }
        return request.exchange();
    }

    protected RestTestClient.ResponseSpec get(String path, String token) {
        return send(HttpMethod.GET, path, token, null);
    }

    protected RestTestClient.ResponseSpec post(String path, String token, String json) {
        return send(HttpMethod.POST, path, token, json);
    }

    protected RestTestClient.ResponseSpec put(String path, String token, String json) {
        return send(HttpMethod.PUT, path, token, json);
    }

    protected RestTestClient.ResponseSpec patch(String path, String token, String json) {
        return send(HttpMethod.PATCH, path, token, json);
    }

    protected RestTestClient.ResponseSpec delete(String path, String token) {
        return send(HttpMethod.DELETE, path, token, null);
    }

    protected RestTestClient.ResponseSpec login(String email, String password) {
        return post("/auth/login", null, """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password));
    }

    protected String tokenFor(User user) {
        return login(user.getEmail(), PASSWORD).expectStatus().isOk()
                .expectBody(LoginResponseDTO.class).returnResult().getResponseBody().getToken();
    }

    protected User saveUser(String email, Role role) {
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(PASSWORD));
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    protected Book saveBook(String title) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor("Test Author");
        book.setIsbn("978%07d".formatted(NEXT_ISBN.incrementAndGet()));
        book.setPublishedYear(2000);
        book.setAvailable(true);
        book.setCreatedAt(LocalDateTime.now());
        return bookRepository.save(book);
    }

    protected Loan saveReturnedLoan(User user, Book book) {
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setBorrowedAt(LocalDateTime.now().minusDays(2));
        loan.setReturnedAt(LocalDateTime.now().minusDays(1));
        loan.setReturned(true);
        return loanRepository.save(loan);
    }
}

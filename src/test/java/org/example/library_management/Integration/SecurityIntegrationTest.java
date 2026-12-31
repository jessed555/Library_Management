package org.example.library_management.Integration;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.example.library_management.Config.Role;
import org.example.library_management.Entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityIntegrationTest extends ApiIntegrationTest {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private String token(String subject, long expiresInMs) {
        return Jwts.builder().subject(subject)
                .expiration(new Date(System.currentTimeMillis() + expiresInMs))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret))).compact();
    }

    @Test
    void registerThenLoginThenUseToken() {
        post("/auth/register", null, """
                {"name": "Security Test", "email": "security@test.com", "password": "password1"}
                """).expectStatus().isCreated();

        String token = tokenFor(userRepository.findByEmail("security@test.com"));

        get("/books", token).expectStatus().isOk();
    }

    @ParameterizedTest
    @CsvSource({"GET,/books", "GET,/loans/me", "GET,/users", "DELETE,/books/1", "PATCH,/users/me"})
    void withoutToken_returns401(String method, String path) {
        send(HttpMethod.valueOf(method), path, null, null).expectStatus().isUnauthorized();
    }

    @Test
    void badTokens_return401() {
        User user = saveUser("user@test.com", Role.USER);
        String id = user.getId().toString();

        get("/books", token(id, 60_000)).expectStatus().isOk();
        get("/books", token(id, -60_000)).expectStatus().isUnauthorized();       // expired
        get("/books", "invalid.token.value").expectStatus().isUnauthorized();
        get("/books", token(id, 60_000) + "x").expectStatus().isUnauthorized();  // signature changed
        get("/books", token("user@test.com", 60_000)).expectStatus().isUnauthorized(); // old email based token
    }

    @Test
    void tokenOfDeletedUser_returns401() {
        User user = saveUser("user@test.com", Role.USER);
        String token = tokenFor(user);
        userRepository.deleteById(user.getId());

        get("/books", token).expectStatus().isUnauthorized();
    }

    @Test
    void wrongPasswordAndUnknownEmail_return401() {
        saveUser("user@test.com", Role.USER);

        login("user@test.com", "wrong-password").expectStatus().isUnauthorized();
        login("nobody@test.com", PASSWORD).expectStatus().isUnauthorized();
    }

    // ---------- Regression: these all used to come back as an empty 401 ----------

    @ParameterizedTest
    @CsvSource({"GET,/users", "DELETE,/users/1", "DELETE,/books/1"})
    void normalUserOnAdminEndpoint_returns403(String method, String path) {
        String token = tokenFor(saveUser("user@test.com", Role.USER));

        send(HttpMethod.valueOf(method), path, token, null)
                .expectStatus().isForbidden()
                .expectBody().jsonPath("$.status").isEqualTo(403);
    }

    @Test
    void normalUserAddingOrEditingBook_returns403() {
        String token = tokenFor(saveUser("user@test.com", Role.USER));
        String book = """
                {"title": "The Hobbit", "author": "J.R.R. Tolkien", "isbn": "9780547928227", "publishedYear": 1937}
                """;

        post("/books", token, book).expectStatus().isForbidden();
        put("/books/1", token, book).expectStatus().isForbidden();
    }

    @Test
    void malformedJson_returns400() {
        String token = tokenFor(saveUser("admin@test.com", Role.ADMIN));
        post("/books", token, "{bad").expectStatus().isBadRequest();
        post("/auth/login", null, "{bad").expectStatus().isBadRequest();
    }

    @Test
    void idThatIsNotANumber_returns400() {
        String token = tokenFor(saveUser("user@test.com", Role.USER));
        get("/books/abc", token).expectStatus().isBadRequest();
    }

    @Test
    void unknownUrl_returns404() {
        String token = tokenFor(saveUser("user@test.com", Role.USER));
        get("/nope", token).expectStatus().isNotFound();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/books", "/books/search", "/books/startsWith/a", "/loans/me", "/users"})
    void sortByUnknownField_returns400NamingTheField(String path) {
        String token = tokenFor(saveUser("admin@test.com", Role.ADMIN));

        String message = get(path + "?sort=nope", token).expectStatus().isBadRequest()
                .expectBody(String.class).returnResult().getResponseBody();
        assertTrue(message.contains("nope"), message);

        get(path + "?sort=id,desc", token).expectStatus().isOk();
    }

    @Test
    void openingErrorPageDirectly_stillNeedsLogin() {
        get("/error", null).expectStatus().isUnauthorized();
    }
}

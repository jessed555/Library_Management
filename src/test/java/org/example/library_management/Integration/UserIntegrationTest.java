package org.example.library_management.Integration;

import org.example.library_management.Config.Role;
import org.example.library_management.Entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserIntegrationTest extends ApiIntegrationTest {

    private static String register(String email, String password) {
        return """
                {"name": "Jesse", "email": "%s", "password": "%s"}
                """.formatted(email, password);
    }

    @Test
    void register_storesHashedPasswordAndNormalRole() {
        post("/auth/register", null, register("new@test.com", PASSWORD)).expectStatus().isCreated()
                .expectBody().jsonPath("$.tokenType").isEqualTo("Bearer");

        User user = userRepository.findByEmail("new@test.com");
        assertEquals("Jesse", user.getName());
        assertEquals(Role.USER, user.getRole());
        assertTrue(passwordEncoder.matches(PASSWORD, user.getPassword()));
    }

    @Test
    void register_cannotMakeYourselfAdmin() {
        post("/auth/register", null, """
                {"name": "Sneaky", "email": "sneaky@test.com", "password": "password1", "role": "ADMIN"}
                """);

        User user = userRepository.findByEmail("sneaky@test.com");
        assertTrue(user == null || user.getRole() == Role.USER);
    }

    @Test
    void emailIsNotCaseSensitive() {
        post("/auth/register", null, register("Jesse@Test.com", PASSWORD)).expectStatus().isCreated();

        post("/auth/register", null, register("jesse@test.com", PASSWORD)).expectStatus().isEqualTo(409);
        login("JESSE@TEST.COM", PASSWORD).expectStatus().isOk();
        assertEquals(1, userRepository.count());
    }

    @Test
    void register_passwordTooLongForBcrypt_returns400() {
        post("/auth/register", null, register("a@test.com", "a".repeat(73))).expectStatus().isBadRequest();
        post("/auth/register", null, register("a@test.com", "é".repeat(40))).expectStatus().isBadRequest();
        post("/auth/register", null, register("a@test.com", "a".repeat(72))).expectStatus().isCreated();
    }

    @Test
    void updateProfile_onlyName_keepsEmailAndPassword() {
        User user = saveUser("user@test.com", Role.USER);

        patch("/users/me", tokenFor(user), "{\"name\": \"New Name\"}").expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("New Name")
                .jsonPath("$.email").isEqualTo("user@test.com");

        login("user@test.com", PASSWORD).expectStatus().isOk();
    }

    @Test
    void updateProfile_newEmail_keepsTheTokenWorking() {
        User user = saveUser("old@test.com", Role.USER);
        String token = tokenFor(user);

        patch("/users/me", token, "{\"email\": \"new@test.com\"}").expectStatus().isOk();

        get("/users/" + user.getId(), token).expectStatus().isOk()
                .expectBody().jsonPath("$.email").isEqualTo("new@test.com");
        login("new@test.com", PASSWORD).expectStatus().isOk();
        login("old@test.com", PASSWORD).expectStatus().isUnauthorized();
    }

    @Test
    void updateProfile_emailOfSomeoneElse_returns409() {
        saveUser("taken@test.com", Role.USER);
        String token = tokenFor(saveUser("user@test.com", Role.USER));

        patch("/users/me", token, "{\"email\": \"TAKEN@test.com\"}").expectStatus().isEqualTo(409);
    }

    @Test
    void changePassword_needsTheCurrentPassword() {
        String token = tokenFor(saveUser("user@test.com", Role.USER));

        patch("/users/me", token, "{\"password\": \"new-password\"}").expectStatus().isBadRequest();
        patch("/users/me", token, """
                {"password": "new-password", "currentPassword": "wrong"}
                """).expectStatus().isBadRequest();
        login("user@test.com", PASSWORD).expectStatus().isOk();

        patch("/users/me", token, """
                {"password": "new-password", "currentPassword": "password1"}
                """).expectStatus().isOk();
        login("user@test.com", PASSWORD).expectStatus().isUnauthorized();
        login("user@test.com", "new-password").expectStatus().isOk();
    }

    @Test
    void usersSeeOnlyThemselvesButAdminsSeeEveryone() {
        User user = saveUser("user@test.com", Role.USER);
        User admin = saveUser("admin@test.com", Role.ADMIN);

        get("/users/" + user.getId(), tokenFor(user)).expectStatus().isOk();
        get("/users/" + admin.getId(), tokenFor(user)).expectStatus().isForbidden();
        get("/users/" + user.getId(), tokenFor(admin)).expectStatus().isOk();
        get("/users", tokenFor(admin)).expectStatus().isOk()
                .expectBody().jsonPath("$.totalElements").isEqualTo(2);
    }

    @Test
    void deleteUser_worksUnlessTheyHaveLoans() {
        String admin = tokenFor(saveUser("admin@test.com", Role.ADMIN));
        User noLoans = saveUser("noloans@test.com", Role.USER);
        User hasLoans = saveUser("hasloans@test.com", Role.USER);
        saveReturnedLoan(hasLoans, saveBook("Test Book"));

        delete("/users/" + noLoans.getId(), admin).expectStatus().isNoContent();
        delete("/users/" + hasLoans.getId(), admin).expectStatus().isEqualTo(409);
        delete("/users/999999", admin).expectStatus().isNotFound();

        assertFalse(userRepository.existsById(noLoans.getId()));
        assertTrue(userRepository.existsById(hasLoans.getId()));
    }
}

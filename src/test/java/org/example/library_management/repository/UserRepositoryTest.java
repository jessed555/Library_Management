package org.example.library_management.repository;

import org.example.library_management.Config.PostgresTestConfig;
import org.example.library_management.Config.Role;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(PostgresTestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private User saved;

    private User newUser(String email) {
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        user.setPassword("hash");
        user.setRole(Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    @BeforeEach
    void setUp() {
        saved = userRepository.saveAndFlush(newUser("User@Test.com"));
    }

    @Test
    void findByEmail_findsTheLowercaseEmail() {
        assertEquals(saved.getId(), userRepository.findByEmail("user@test.com").getId());
        assertNull(userRepository.findByEmail("nobody@test.com"));
    }

    @Test
    void existsByEmail() {
        assertTrue(userRepository.existsByEmail("user@test.com"));
        assertFalse(userRepository.existsByEmail("nobody@test.com"));
    }

    @Test
    void existsByEmailAndIdNot_ignoresTheUserThemselves() {
        User other = userRepository.save(newUser("other@test.com"));

        assertFalse(userRepository.existsByEmailAndIdNot("user@test.com", saved.getId()));
        assertTrue(userRepository.existsByEmailAndIdNot("user@test.com", other.getId()));
    }

    @Test
    void databaseRefusesDuplicateEmail() {
        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(newUser("USER@test.com")));
    }

    @Test
    void databaseRefusesUppercaseEmailAddedBySql() {
        // Such an account could never log in, because login looks for the lowercase email
        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO users(name, email, password, role) VALUES ('Admin', 'Admin@Test.com', 'hash', 'ADMIN')"));
    }
}

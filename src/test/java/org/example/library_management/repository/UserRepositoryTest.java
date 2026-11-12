package org.example.library_management.repository;

import org.example.library_management.Config.Role;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.UserRepository;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;

@DataJpaTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("library_test")
                    .withUsername("test")
                    .withPassword("test");
    @Autowired
    private UserRepository userRepository;

    private User newUser(){
        User user = new User();
        user.setPassword("asd123!");
        user.setCreatedAt(LocalDateTime.now());
        user.setName("TestUser");
        user.setEmail("TestEmail123@gmail.com");
        user.setRole(Role.USER);
        return user;
    }
    @Test
    void existsByEmail_success(){
        User user = newUser();
        userRepository.save(user);
        boolean response=userRepository.existsByEmail(user.getEmail());
        assertTrue(response);
    }
    @Test
    void existsByEmail_False(){
        boolean response = userRepository.existsByEmail("TestEmail1234151231254125123");
        assertFalse(response);
    }
    @Test
    void findByEmail_success(){
        User user = newUser();
        userRepository.save(user);
        User user1 = userRepository.findByEmail(user.getEmail());
        assertEquals(user.getEmail(), user1.getEmail());
        assertEquals(user.getName(), user1.getName());
        assertEquals(user.getRole(), user1.getRole());
    }
}

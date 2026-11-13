package org.example.library_management.Integration;

import org.example.library_management.Config.Role;
import org.example.library_management.Config.WithMockCustomUser;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Testcontainers
class UserIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17").withDatabaseName("library_test").withUsername("test").withPassword("test");
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserRepository userRepository;

    @Test
    public void UserIntegrationTestRegistration() throws Exception {
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                 {
                 "name": "Jesse",
                 "email": "testemail123@test.com",
                 "password": "tester123!"
                 }
                """)).andExpect(status().isCreated()).andExpect(jsonPath("$.tokenType").value("Bearer"));
        User user=userRepository.findByEmail("testemail123@test.com");
        assertNotEquals("tester123!",user.getPassword());
        assertEquals("Jesse",user.getName());
        assertEquals(Role.USER,user.getRole());
        assertTrue(passwordEncoder.matches("tester123!", user.getPassword()));
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                 {
                 "name": "Jesse",
                 "email": "testemail123@test.com",
                 "password": "tester123!"
                 }
                """)).andExpect(status().is(409));


    }
}


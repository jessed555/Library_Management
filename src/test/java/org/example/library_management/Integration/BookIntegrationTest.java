package org.example.library_management.Integration;

import org.example.library_management.Config.WithMockCustomUser;
import org.example.library_management.Repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.test.context.support.WithMockUser;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Testcontainers
class BookIntegrationTest {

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
    private BookRepository bookRepository;

    @Test
    @WithMockCustomUser( id = 2L,
            email = "admin@example.com",
            role = "ADMIN")
    public void bookCreationAndRetrieval() throws Exception {
        MvcResult result = mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                  {
                                  "title": "The Hobbit",
                                  "author": "J.R.R. Tolkien",
                                  "isbn": "9780547928227",
                                  "published_year": 1937
                                }
                                """))
                .andExpect(status().is(200))
                .andReturn();
    }
}

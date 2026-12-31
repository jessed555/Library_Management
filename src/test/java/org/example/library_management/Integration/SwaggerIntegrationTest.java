package org.example.library_management.Integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

class SwaggerIntegrationTest extends ApiIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode docs;

    @BeforeEach
    void loadDocsWithoutLoggingIn() {
        docs = objectMapper.readTree(get("/v3/api-docs", null).expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody());
    }

    private JsonNode endpoint(String path, String method) {
        JsonNode endpoint = docs.path("paths").path(path).path(method);
        assertFalse(endpoint.isMissingNode(), method + " " + path + " is not in the docs");
        return endpoint;
    }

    private Set<String> statusCodes(String path, String method) {
        return new TreeSet<>(endpoint(path, method).path("responses").propertyNames());
    }

    @Test
    void pageIsPublicButEndpointsStillNeedAToken() {
        get("/swagger-ui/index.html", null).expectStatus().isOk();
        get("/swagger-ui.html", null).expectStatus().is3xxRedirection();

        get("/books", null).expectStatus().isUnauthorized();
        get("/users", null).expectStatus().isUnauthorized();
    }

    @Test
    void everyEndpointHasASummary() {
        int count = 0;
        for (Map.Entry<String, JsonNode> path : docs.path("paths").properties()) {
            for (Map.Entry<String, JsonNode> method : path.getValue().properties()) {
                assertTrue(method.getValue().hasNonNull("summary"),
                        method.getKey() + " " + path.getKey() + " needs an @Operation summary");
                count++;
            }
        }
        assertTrue(count > 0);
    }

    @Test
    void statusCodesMatchWhatTheApiReturns() {
        assertEquals(Set.of("201", "400", "404", "409"), statusCodes("/loans", "post"));
        assertEquals(Set.of("204", "400", "403", "404", "409"), statusCodes("/books/{id}", "delete"));
        assertEquals(Set.of("200", "400", "401"), statusCodes("/auth/login", "post"));
    }

    @Test
    void onlyRegisterAndLoginWorkWithoutAToken() {
        assertEquals("bearerAuth", docs.path("security").path(0).propertyNames().iterator().next());
        // An empty list means "no token needed". A missing one means "use the default above"
        assertTrue(endpoint("/auth/login", "post").path("security").isArray());
        assertTrue(endpoint("/auth/login", "post").path("security").isEmpty());
        assertTrue(endpoint("/auth/register", "post").path("security").isArray());
        assertTrue(endpoint("/books", "get").path("security").isMissingNode());
    }

    @Test
    void pagingIsShownAsSeparateParameters() {
        Set<String> names = new TreeSet<>();
        endpoint("/books", "get").path("parameters").forEach(parameter -> names.add(parameter.path("name").asString()));
        assertEquals(Set.of("page", "size", "sort"), names);
    }
}

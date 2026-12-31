package org.example.library_management.Controller;

import org.example.library_management.DTO.LoginRequestDTO;
import org.example.library_management.DTO.LoginResponseDTO;
import org.example.library_management.DTO.RegisterRequestDTO;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Filter.JwtAuthenticationFilter;
import org.example.library_management.Service.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthenticationController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthenticationControllerTest {

    @MockitoBean
    private AuthenticationService authenticationService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    private MockMvc mockMvc;

    private static String registerJson(String name, String email, String password) {
        return """
                {"name": "%s", "email": "%s", "password": "%s"}
                """.formatted(name, email, password);
    }

    @Test
    void register_valid_returns201AndToken() throws Exception {
        when(authenticationService.register(any(RegisterRequestDTO.class)))
                .thenReturn(new LoginResponseDTO("token", "Bearer"));

        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Test User", "user@test.com", "password1")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @ParameterizedTest(name = "{0} = \"{2}{3}\"")
    @CsvSource({
            "name,     '',        user@test.com, password1",
            "email,    Test User, notanemail,    password1",
            "email,    Test User, '',            password1",
            "password, Test User, user@test.com, a",
            "password, Test User, user@test.com, ''",
    })
    void register_invalidField_returns400NamingTheField(String field, String name, String email, String password) throws Exception {
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(name, email, password)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$." + field).exists());

        verifyNoInteractions(authenticationService);
    }

    @Test
    void register_missingPassword_returns400() throws Exception {
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Test User", "email": "user@test.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.password").exists());
    }

    @Test
    void register_duplicateEmail_returns409() throws Exception {
        when(authenticationService.register(any(RegisterRequestDTO.class)))
                .thenThrow(new DuplicateEmailException("user@test.com"));

        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Test User", "user@test.com", "password1")))
                .andExpect(status().isConflict());
    }

    @Test
    void login_valid_returns200AndToken() throws Exception {
        when(authenticationService.login(any(LoginRequestDTO.class)))
                .thenReturn(new LoginResponseDTO("token", "Bearer"));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "user@test.com", "password": "password1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"));
    }

    @Test
    void login_missingPassword_returns400() throws Exception {
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "user@test.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.password").exists());

        verifyNoInteractions(authenticationService);
    }
}

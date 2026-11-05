package org.example.library_management.Controller;

import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.Exception.DuplicateEmailException;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AuthenticationControllerTest {
/*
    @Test
    void addUser_return_200() throws Exception{
        when(userService.addUser(any(UserRequestDTO.class)))
                .thenReturn(getUserResponseDTO());

        mockMvc.perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                    {
                        "name": "Test User",
                        "email": "testuser@gmail.com",
                        "password": "Test123!"
                    }
                """)).andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value("testuser@gmail.com"))
                .andExpect(jsonPath("$.role").value("USER"));

    }
    @Test
    void addUser_return_400() throws Exception{
        when(userService.addUser(any(UserRequestDTO.class)))
                .thenReturn(getUserResponseDTO());

        mockMvc.perform(
                post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "name": "Test User",
                        "email": "",
                        "password": "Test123!"
                    }
                """)).andExpect(status().isBadRequest());
        verify(userService, never()).addUser(any());
    }
    @Test
    void addUser_DuplicateEmailException() throws Exception{
        when(userService.addUser(any(UserRequestDTO.class)))
                .thenThrow(new DuplicateEmailException("testuser@gmail.com"));

        mockMvc.perform(
                post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "name": "Test User",
                        "email": "testuser@gmail.com",
                        "password": "Test123!"
                    }
                """)).andExpect(status().is(409));
    }

 */
}

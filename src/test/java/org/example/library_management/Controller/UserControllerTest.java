package org.example.library_management.Controller;

import org.example.library_management.Config.Role;

import org.example.library_management.DTO.UserRequestDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.UserRepository;
import org.example.library_management.Service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.JacksonComponentModule;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
public class UserControllerTest {
    @MockitoBean
    private UserService userService;
    @Autowired
    private MockMvc mockMvc;


    private UserResponseDTO getUserResponseDTO(){
        return new UserResponseDTO(1L,"Test User","testuser@gmail.com", Role.USER, LocalDateTime.now());
    }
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
    @Test
    void getUser_return_200() throws Exception {
        when(userService.getUser(1L)).thenReturn(getUserResponseDTO());
        mockMvc.perform(get("/users/1")).andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value("testuser@gmail.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }
    @Test
    void getUser_return_404() throws Exception {
        when(userService.getUser(1L)).thenThrow(UserNotFoundException.class);
        mockMvc.perform(get("/users/1")).andExpect(status().is(404));
    }
    @Test
    void getAllUsers_return_200() throws Exception{
        List<UserResponseDTO> users = new ArrayList<>();
        users.add(getUserResponseDTO());
        UserResponseDTO user2 = getUserResponseDTO();
        user2.setId(2L);
        user2.setName("Test User2");
        user2.setEmail("TestUser2@gmail.com");
        users.add(user2);
        Page page = new PageImpl(users,PageRequest.of(0,2),3);

        when(userService.getAllUsers(any(Pageable.class))).thenReturn(page);
        mockMvc.perform(get("/users")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Test User"))
                .andExpect(jsonPath("$.content[0].email").value("testuser@gmail.com"))
                .andExpect(jsonPath("$.content[0].role").value("USER"))
                .andExpect(jsonPath("$.content[1].name").value("Test User2"))
                .andExpect(jsonPath("$.content[1].email").value("TestUser2@gmail.com"))
                .andExpect(jsonPath("$.content[1].role").value("USER"));
    }
    @Test
    void deleteUser_NoContent()throws Exception{
        mockMvc.perform(delete("/users/1")).andExpect(status().isNoContent());
    }
}

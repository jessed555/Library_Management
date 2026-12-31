package org.example.library_management.Controller;

import org.example.library_management.Config.Role;
import org.example.library_management.DTO.UpdateProfilePatchDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.HasLoansException;
import org.example.library_management.Exception.InvalidCurrentPasswordException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Filter.JwtAuthenticationFilter;
import org.example.library_management.Service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    private MockMvc mockMvc;

    private UserResponseDTO user(Long id) {
        return new UserResponseDTO(id, "User " + id, "user" + id + "@test.com", Role.USER, LocalDateTime.now());
    }

    @Test
    void getUser_returnsUserWithoutPassword() throws Exception {
        when(userService.getUser(1L)).thenReturn(user(1L));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("User 1"))
                .andExpect(jsonPath("$.email").value("user1@test.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void getUser_notFound_returns404() throws Exception {
        when(userService.getUser(1L)).thenThrow(new UserNotFoundException(1L));
        mockMvc.perform(get("/users/1")).andExpect(status().isNotFound());
    }

    @Test
    void getAllUsers_returnsPage() throws Exception {
        when(userService.getAllUsers(PageRequest.of(0, 2)))
                .thenReturn(new PageImpl<>(List.of(user(1L), user(2L)), PageRequest.of(0, 2), 3));

        mockMvc.perform(get("/users").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("User 1"))
                .andExpect(jsonPath("$.content[1].name").value("User 2"))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void deleteUser_returns204() throws Exception {
        mockMvc.perform(delete("/users/1")).andExpect(status().isNoContent());
        verify(userService).deleteUser(1L);
    }

    @Test
    void deleteUser_withLoans_returns409() throws Exception {
        doThrow(new HasLoansException("has loans")).when(userService).deleteUser(1L);
        mockMvc.perform(delete("/users/1")).andExpect(status().isConflict());
    }

    @Test
    void updateMyProfile_onlyName_isAccepted() throws Exception {
        when(userService.updateMyProfile(any())).thenReturn(user(1L));

        mockMvc.perform(patch("/users/me").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"New Name\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<UpdateProfilePatchDTO> request = ArgumentCaptor.forClass(UpdateProfilePatchDTO.class);
        verify(userService).updateMyProfile(request.capture());
        assertEquals("New Name", request.getValue().getName());
        assertNull(request.getValue().getEmail());
        assertNull(request.getValue().getPassword());
    }

    @ParameterizedTest(name = "{0} = \"{1}\"")
    @CsvSource({
            "name,     a",
            "name,     '   '",
            "email,    notanemail",
            "email,    ''",
            "password, short",
            "password, '          '",
    })
    void updateMyProfile_invalidField_returns400NamingTheField(String field, String value) throws Exception {
        mockMvc.perform(patch("/users/me").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"%s\": \"%s\"}".formatted(field, value)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$." + field).exists());

        verifyNoInteractions(userService);
    }

    @Test
    void updateMyProfile_wrongCurrentPassword_returns400() throws Exception {
        when(userService.updateMyProfile(any())).thenThrow(new InvalidCurrentPasswordException());

        mockMvc.perform(patch("/users/me").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\": \"new-password\", \"currentPassword\": \"wrong\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateMyProfile_duplicateEmail_returns409() throws Exception {
        when(userService.updateMyProfile(any())).thenThrow(new DuplicateEmailException("taken@test.com"));

        mockMvc.perform(patch("/users/me").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"taken@test.com\"}"))
                .andExpect(status().isConflict());
    }
}

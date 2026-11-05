package org.example.library_management.Controller;


import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Filter.JwtAuthenticationFilter;
import org.example.library_management.Service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(LoanController.class)
@AutoConfigureMockMvc(addFilters = false)
public class LoanControllerTest {
    @MockitoBean
    private LoanService loanService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private LoanRequestDTO getRequestDTO(){
        return new LoanRequestDTO(1L);
    }
    private LoanResponseDTO getResponseDTO(){
        return new LoanResponseDTO(1L,1L,1L, LocalDateTime.now(),null,false);
    }
    @Test
    void borrowBook_shouldReturn201() throws Exception {
        LoanRequestDTO loanRequestDTO = getRequestDTO();
        LoanResponseDTO loanResponseDTO = getResponseDTO();
        when(loanService.borrowBook(any(LoanRequestDTO.class))).thenReturn(loanResponseDTO);
        mockMvc.perform(post("/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loanRequestDTO)))
                .andExpect(status().is(201))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(1L))
                .andExpect(jsonPath("$.bookId").value(1L))
                .andExpect(jsonPath("$.borrowedAt").isNotEmpty())
                .andExpect(jsonPath("$.returned").value(false));

        verify(loanService).borrowBook(any(LoanRequestDTO.class));
    }
    @Test
    void borrowBook_userNotFound_shouldReturn404() throws Exception {
        when(loanService.borrowBook(any(LoanRequestDTO.class)))
                .thenThrow(new UserNotFoundException(1L));

        mockMvc.perform(post("/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getRequestDTO())))
                .andExpect(status().isNotFound());
    }
    @Test
    void returnBook_shouldReturn204() throws Exception{
        mockMvc.perform(put("/loans/return/1")).andExpect(status().isNoContent());

        verify(loanService).returnBook(1L);
    }

}

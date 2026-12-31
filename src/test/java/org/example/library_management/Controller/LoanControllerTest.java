package org.example.library_management.Controller;

import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Exception.*;
import org.example.library_management.Filter.JwtAuthenticationFilter;
import org.example.library_management.Service.LoanService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoanController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoanControllerTest {
    @MockitoBean
    private LoanService loanService;
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired
    private MockMvc mockMvc;

    private LoanResponseDTO loan() {
        return new LoanResponseDTO(1L, 2L, 3L, LocalDateTime.now(), null, false);
    }

    @Test
    void borrowBook_returns201AndPassesTheBookIdOn() throws Exception {
        when(loanService.borrowBook(any(LoanRequestDTO.class))).thenReturn(loan());

        mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content("{\"bookId\": 3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(2))
                .andExpect(jsonPath("$.bookId").value(3))
                .andExpect(jsonPath("$.borrowedAt").isNotEmpty())
                .andExpect(jsonPath("$.returned").value(false));

        ArgumentCaptor<LoanRequestDTO> request = ArgumentCaptor.forClass(LoanRequestDTO.class);
        verify(loanService).borrowBook(request.capture());
        assertEquals(3L, request.getValue().getBookId());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"bookId\": null}", "{\"bookId\": 0}", "{\"bookId\": -1}"})
    void borrowBook_invalidBookId_returns400(String json) throws Exception {
        mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.bookId").exists());

        verifyNoInteractions(loanService);
    }

    static Stream<Arguments> borrowErrors() {
        return Stream.of(
                Arguments.of(new BookNotFoundException(3L), 404),
                Arguments.of(new UserNotFoundException(2L), 404),
                Arguments.of(new BookNotAvailableException(3L), 409),
                Arguments.of(new ActiveLoanException("too many"), 409),
                Arguments.of(new ObjectOptimisticLockingFailureException(Book.class, 3L), 409)
        );
    }

    @ParameterizedTest
    @MethodSource("borrowErrors")
    void borrowBook_errorsHaveTheRightStatus(RuntimeException error, int expectedStatus) throws Exception {
        when(loanService.borrowBook(any(LoanRequestDTO.class))).thenThrow(error);

        mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content("{\"bookId\": 3}"))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    void databaseErrorsDoNotLeakTableDetails() throws Exception {
        when(loanService.borrowBook(any(LoanRequestDTO.class)))
                .thenThrow(new DataIntegrityViolationException("violates constraint fk_book on table loans"));

        mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content("{\"bookId\": 3}"))
                .andExpect(status().isConflict())
                .andExpect(content().string(not(containsString("fk_book"))));
    }

    @Test
    void returnBook_returns204() throws Exception {
        mockMvc.perform(put("/loans/1/return")).andExpect(status().isNoContent());
        verify(loanService).returnBook(1L);
    }

    @Test
    void returnBook_alreadyReturned_returns409() throws Exception {
        doThrow(new LoanAlreadyReturnedException("already returned")).when(loanService).returnBook(1L);
        mockMvc.perform(put("/loans/1/return")).andExpect(status().isConflict());
    }

    @Test
    void returnBook_notFound_returns404() throws Exception {
        doThrow(new LoanNotFoundException(1L)).when(loanService).returnBook(1L);
        mockMvc.perform(put("/loans/1/return")).andExpect(status().isNotFound());
    }

    @Test
    void myLoans_returnsPage() throws Exception {
        when(loanService.viewMyLoans(PageRequest.of(0, 5))).thenReturn(new PageImpl<>(List.of(loan())));

        mockMvc.perform(get("/loans/me").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].bookId").value(3));
    }
}

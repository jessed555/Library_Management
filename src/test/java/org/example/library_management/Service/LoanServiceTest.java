
package org.example.library_management.Service;

import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.ActiveLoanException;
import org.example.library_management.Exception.BookNotAvailableException;
import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Config.Role;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private LoanService loanService;

    private Book newBook() {
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("1234567890");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        return book;
    }

    private User newUser() {
        User user = new User();
        user.setId(1L);
        user.setName("TestUser");
        user.setEmail("test@gmail.com");
        user.setPassword("asd123!");
        user.setRole(Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    @Test
    void borrowBook_success() {
        Book book = newBook();
        User user = newUser();

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.findTotalLoansByIdAndActivity(1L, false))
                .thenReturn(1);

        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(1L);
            return loan;
        });

        LoanResponseDTO response =
                loanService.borrowBook(new LoanRequestDTO(1L));

        assertEquals(1L, response.getBookId());
        assertEquals(1L, response.getUserId());
        assertFalse(response.isReturned());
        assertNull(response.getReturnedAt());
        assertNotNull(response.getBorrowedAt());

        verify(loanRepository).save(any(Loan.class));
        assertFalse(book.isAvailable());
    }

    @Test
    void borrowBook_bookNotFound_throwBookNotFoundException() {
        User user = newUser();

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                BookNotFoundException.class,
                () -> loanService.borrowBook(new LoanRequestDTO(1L))
        );

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrowBook_bookNotAvailable_throwBookNotAvailableException() {
        User user = newUser();
        Book book = newBook();
        book.setAvailable(false);

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(
                BookNotAvailableException.class,
                () -> loanService.borrowBook(new LoanRequestDTO(1L))
        );

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrowBook_activeLoan_throwActiveLoanException() {
        User user = newUser();
        Book book = newBook();

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.findTotalLoansByIdAndActivity(1L, false))
                .thenReturn(2);

        assertThrows(
                ActiveLoanException.class,
                () -> loanService.borrowBook(new LoanRequestDTO(1L))
        );

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void borrowBook_unauthenticatedUser_throwAccessDeniedException() {
        when(currentUserService.getCurrentUser())
                .thenThrow(new AccessDeniedException("User is not authenticated"));

        assertThrows(
                AccessDeniedException.class,
                () -> loanService.borrowBook(new LoanRequestDTO(1L))
        );

        verify(bookRepository, never()).findById(any());
        verify(loanRepository, never()).save(any(Loan.class));
    }
}

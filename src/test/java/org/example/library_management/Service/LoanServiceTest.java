package org.example.library_management.Service;

import org.example.library_management.Config.Role;
import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.*;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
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
    private UserRepository userRepository;
    @Mock
    private CurrentUserService currentUserService;
    @InjectMocks
    private LoanService loanService;

    private Book newBook(boolean available) {
        Book book = new Book();
        book.setId(10L);
        book.setTitle("Test Book");
        book.setAvailable(available);
        return book;
    }

    private User newUser(Long id, Role role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        return user;
    }

    private Loan newLoan(User owner, Book book) {
        Loan loan = new Loan();
        loan.setId(100L);
        loan.setUser(owner);
        loan.setBook(book);
        loan.setBorrowedAt(LocalDateTime.now().minusDays(3));
        return loan;
    }

    private User loggedInBorrower() {
        User user = newUser(1L, Role.USER);
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(userRepository.findByIdForBorrowing(1L)).thenReturn(Optional.of(user));
        return user;
    }

    // ---------- borrowBook ----------

    @Test
    void borrowBook_oneActiveLoan_createsLoanAndMarksBookUnavailable() {
        loggedInBorrower();
        Book book = newBook(true);
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));
        when(loanRepository.findTotalLoansByIdAndActivity(1L, false)).thenReturn(1);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(100L);
            return loan;
        });

        LoanResponseDTO response = loanService.borrowBook(new LoanRequestDTO(10L));

        assertEquals(100L, response.getId());
        assertEquals(10L, response.getBookId());
        assertEquals(1L, response.getUserId());
        assertFalse(response.isReturned());
        assertNull(response.getReturnedAt());
        assertNotNull(response.getBorrowedAt());
        assertFalse(book.isAvailable());
    }

    @Test
    void borrowBook_someoneElseBorrowedItFirst_savesNoLoan() {
        loggedInBorrower();
        Book book = newBook(true);
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));
        when(bookRepository.saveAndFlush(book))
                .thenThrow(new ObjectOptimisticLockingFailureException(Book.class, 10L));

        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> loanService.borrowBook(new LoanRequestDTO(10L)));

        verify(loanRepository, never()).save(any());
    }

    @Test
    void borrowBook_bookNotFound_throws() {
        loggedInBorrower();
        when(bookRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> loanService.borrowBook(new LoanRequestDTO(10L)));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void borrowBook_bookNotAvailable_throws() {
        loggedInBorrower();
        when(bookRepository.findById(10L)).thenReturn(Optional.of(newBook(false)));

        assertThrows(BookNotAvailableException.class, () -> loanService.borrowBook(new LoanRequestDTO(10L)));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void borrowBook_twoActiveLoans_throwsAndLeavesBookAvailable() {
        loggedInBorrower();
        Book book = newBook(true);
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));
        when(loanRepository.findTotalLoansByIdAndActivity(1L, false)).thenReturn(2);

        assertThrows(ActiveLoanException.class, () -> loanService.borrowBook(new LoanRequestDTO(10L)));

        assertTrue(book.isAvailable());
        verify(loanRepository, never()).save(any());
    }

    @Test
    void borrowBook_userNoLongerExists_throws() {
        when(currentUserService.getCurrentUser()).thenReturn(newUser(1L, Role.USER));
        when(userRepository.findByIdForBorrowing(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> loanService.borrowBook(new LoanRequestDTO(10L)));
        verifyNoInteractions(bookRepository, loanRepository);
    }

    @Test
    void borrowBook_notLoggedIn_throws() {
        when(currentUserService.getCurrentUser()).thenThrow(new AccessDeniedException("User is not authenticated"));

        assertThrows(AccessDeniedException.class, () -> loanService.borrowBook(new LoanRequestDTO(10L)));
        verifyNoInteractions(bookRepository, loanRepository);
    }

    // ---------- returnBook ----------

    @Test
    void returnBook_owner_closesLoanAndFreesBook() {
        User owner = newUser(1L, Role.USER);
        Book book = newBook(false);
        Loan loan = newLoan(owner, book);
        when(currentUserService.getCurrentUser()).thenReturn(owner);
        when(loanRepository.findById(100L)).thenReturn(Optional.of(loan));

        loanService.returnBook(100L);

        assertTrue(loan.isReturned());
        assertNotNull(loan.getReturnedAt());
        assertTrue(book.isAvailable());
    }

    @Test
    void returnBook_adminCanReturnForSomeoneElse() {
        Book book = newBook(false);
        Loan loan = newLoan(newUser(1L, Role.USER), book);
        when(currentUserService.getCurrentUser()).thenReturn(newUser(2L, Role.ADMIN));
        when(loanRepository.findById(100L)).thenReturn(Optional.of(loan));

        loanService.returnBook(100L);

        assertTrue(loan.isReturned());
        assertTrue(book.isAvailable());
    }

    @Test
    void returnBook_otherUsersLoan_throwsAndChangesNothing() {
        Book book = newBook(false);
        Loan loan = newLoan(newUser(1L, Role.USER), book);
        when(currentUserService.getCurrentUser()).thenReturn(newUser(2L, Role.USER));
        when(loanRepository.findById(100L)).thenReturn(Optional.of(loan));

        assertThrows(AccessDeniedException.class, () -> loanService.returnBook(100L));

        assertFalse(loan.isReturned());
        assertFalse(book.isAvailable());
    }

    @Test
    void returnBook_alreadyReturned_throwsAndDoesNotFreeTheBookAgain() {
        // The book may be on loan to someone else by now, so it must stay unavailable
        User owner = newUser(1L, Role.USER);
        Book book = newBook(false);
        Loan loan = newLoan(owner, book);
        LocalDateTime firstReturn = LocalDateTime.now().minusDays(1);
        loan.setReturned(true);
        loan.setReturnedAt(firstReturn);
        when(currentUserService.getCurrentUser()).thenReturn(owner);
        when(loanRepository.findById(100L)).thenReturn(Optional.of(loan));

        assertThrows(LoanAlreadyReturnedException.class, () -> loanService.returnBook(100L));

        assertEquals(firstReturn, loan.getReturnedAt());
        assertFalse(book.isAvailable());
    }

    @Test
    void returnBook_loanNotFound_throws() {
        when(currentUserService.getCurrentUser()).thenReturn(newUser(1L, Role.USER));
        when(loanRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(LoanNotFoundException.class, () -> loanService.returnBook(100L));
    }

    // ---------- viewMyLoans ----------

    @Test
    void viewMyLoans_asksOnlyForTheCurrentUsersLoans() {
        User user = newUser(1L, Role.USER);
        Pageable pageable = PageRequest.of(0, 10);
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(loanRepository.findAllByUserId(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(newLoan(user, newBook(false)))));

        Page<LoanResponseDTO> loans = loanService.viewMyLoans(pageable);

        assertEquals(1, loans.getTotalElements());
        assertEquals(100L, loans.getContent().getFirst().getId());
        assertEquals(1L, loans.getContent().getFirst().getUserId());
        assertEquals(10L, loans.getContent().getFirst().getBookId());
    }
}

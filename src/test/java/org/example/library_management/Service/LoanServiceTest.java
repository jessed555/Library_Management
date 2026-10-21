package org.example.library_management.Service;

import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.ActiveLoanException;
import org.example.library_management.Exception.BookNotAvailableException;
import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoanServiceTest {
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private LoanService loanService;

    @Mock
    private Pageable pageable;

    //arrange->act->assert

    private Book newBook(){
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("1234567890");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        return book;
    }
    private User newUser(){
        User user = new User();
        user.setPassword("asd123!");
        user.setCreatedAt(LocalDateTime.now());
        user.setName("TestUser");
        user.setEmail("TestEmail123@gmail.com");
        user.setId(1L);
        return user;
    }
    @Test
    void borrowBook_success(){
        Book book= newBook();
        User user= newUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.findTotalLoansByIdAndActivity(1L,false)).thenReturn(1);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(1L);
            return loan;
        });
        LoanResponseDTO loanResponseDTO = loanService.borrowBook(new LoanRequestDTO(1L,1L));
        assertEquals(1L,loanResponseDTO.getBookId());
        assertEquals(1L,loanResponseDTO.getUserId());
        verify(loanRepository).save(any(Loan.class));
        verify(bookRepository).save(book);
        assertFalse(book.isAvailable());
        assertFalse(loanResponseDTO.isReturned());
        assertNull(loanResponseDTO.getReturnedAt());
        assertNotNull(loanResponseDTO.getBorrowedAt());
    }
    @Test
    void borrowBook_bookNotFound_throwBookNotFoundException(){
        User user=newUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, ()->loanService.borrowBook(new LoanRequestDTO(1L,1L)));
        verify(loanRepository,never()).save(any(Loan.class));
    }
    @Test
    void borrowBook_bookNotAvailable_throwBookNotAvailableException(){
        User user=newUser();
        Book book=newBook();
        book.setAvailable(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        assertThrows(BookNotAvailableException.class,()->loanService.borrowBook(new LoanRequestDTO(1L,1L)));
        verify(loanRepository,never()).save(any(Loan.class));
    }
    @Test
    void borrowBook_ActiveLoan_throwActiveLoanException(){
        User user=newUser();
        Book book=newBook();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.findTotalLoansByIdAndActivity(1L,false)).thenReturn(3);
        assertThrows(ActiveLoanException.class,()->loanService.borrowBook(new LoanRequestDTO(1L,1L)));
        verify(loanRepository,never()).save(any(Loan.class));
    }

    @Test
    void borrowBook_userDoesNotExist_throwUserNotFoundException(){
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class,()->loanService.borrowBook(new LoanRequestDTO(1L,1L)));
        verify(loanRepository,never()).save(any(Loan.class));
    }
}

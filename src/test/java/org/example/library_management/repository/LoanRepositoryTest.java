package org.example.library_management.repository;

import org.example.library_management.Config.Role;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LoanRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("library_test")
                    .withUsername("test")
                    .withPassword("test");
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private LoanRepository loanRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void findTotalLoansByIdAndActivity(){
        Book book = new Book();
        book.setAvailable(false);
        book.setAuthor("Test Author");
        book.setTitle("Test Title");
        book.setIsbn("1234567890");
        book.setPublishedYear(2001);
        book.setCreatedAt(LocalDateTime.now());
        User user = new User();
        user.setRole(Role.USER);
        user.setPassword("123456890");
        user.setCreatedAt(LocalDateTime.now());
        user.setEmail("TestEmail@gmail.com");
        user.setName("Test User");
        Loan loan = new Loan();
        loan.setReturned(false);
        loan.setUser(user);
        loan.setBorrowedAt(LocalDateTime.now());
        loan.setReturnedAt(null);
        loan.setBook(book);
        Book savedBook = bookRepository.save(book);
        User savedUser = userRepository.save(user);
        Loan savedLoan = loanRepository.save(loan);
        long total = loanRepository.findTotalLoansByIdAndActivity(savedUser.getId(), false);
        assertEquals(1L,total);

    }
}

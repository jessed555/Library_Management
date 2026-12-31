package org.example.library_management.repository;

import org.example.library_management.Config.PostgresTestConfig;
import org.example.library_management.Config.Role;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(PostgresTestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LoanRepositoryTest {

    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private LoanRepository loanRepository;
    @Autowired
    private UserRepository userRepository;

    private User reader;
    private User otherReader;
    private User newReader;
    private Book borrowed;
    private Book neverBorrowed;

    private User saveUser(String email) {
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        user.setPassword("hash");
        user.setRole(Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private Book saveBook(String isbn) {
        Book book = new Book();
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        book.setIsbn(isbn);
        book.setPublishedYear(2001);
        book.setCreatedAt(LocalDateTime.now());
        return bookRepository.save(book);
    }

    private void saveLoan(User user, boolean returned) {
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(borrowed);
        loan.setBorrowedAt(LocalDateTime.now());
        loan.setReturned(returned);
        loanRepository.save(loan);
    }

    @BeforeEach
    void setUp() {
        reader = saveUser("reader@test.com");
        otherReader = saveUser("other@test.com");
        newReader = saveUser("new@test.com");
        borrowed = saveBook("1234567890");
        neverBorrowed = saveBook("0987654321");
        saveLoan(reader, true);
        saveLoan(reader, true);
        saveLoan(reader, false);
        saveLoan(otherReader, false);
    }

    @Test
    void findTotalLoans_countsOnlyThatUserAndThatState() {
        assertEquals(1, loanRepository.findTotalLoansByIdAndActivity(reader.getId(), false));
        assertEquals(2, loanRepository.findTotalLoansByIdAndActivity(reader.getId(), true));
        assertEquals(0, loanRepository.findTotalLoansByIdAndActivity(newReader.getId(), false));
    }

    @Test
    void findAllByUserId_returnsOnlyThatUsersLoansInPages() {
        Page<Loan> page = loanRepository.findAllByUserId(reader.getId(), PageRequest.of(0, 2));

        assertEquals(3, page.getTotalElements());
        assertEquals(2, page.getContent().size());
        assertTrue(page.getContent().stream().allMatch(loan -> loan.getUser().getId().equals(reader.getId())));
    }

    @Test
    void existsByBookAndUser() {
        assertTrue(loanRepository.existsByBookId(borrowed.getId()));
        assertFalse(loanRepository.existsByBookId(neverBorrowed.getId()));
        assertTrue(loanRepository.existsByUserId(reader.getId()));
        assertFalse(loanRepository.existsByUserId(newReader.getId()));
    }
}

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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final CurrentUserService currentUserService;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository, CurrentUserService currentUserService) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.currentUserService = currentUserService;
    }

    LoanResponseDTO mapToLoanResponseDTO(Loan loan) {
        return new LoanResponseDTO(loan.getId(), loan.getUser().getId(), loan.getBook().getId(), loan.getBorrowedAt(), loan.getReturnedAt(), loan.isReturned());
    }

    @Transactional
    public LoanResponseDTO borrowBook(LoanRequestDTO loan) {

        User user = currentUserService.getCurrentUser();

        Book book = bookRepository.findById(loan.getBook_id()).orElseThrow(() -> new BookNotFoundException(loan.getBook_id()));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(book.getId());
        }

        if (loanRepository.findTotalLoansByIdAndActivity(user.getId(), false) >= 2) {
            throw new ActiveLoanException("User has too many Active Loans");
        }

        Loan saveLoan = new Loan();
        saveLoan.setBorrowedAt(LocalDateTime.now());
        saveLoan.setBook(book);
        saveLoan.setUser(user);
        saveLoan.setReturned(false);

        loanRepository.save(saveLoan);

        book.setAvailable(false);

        return mapToLoanResponseDTO(saveLoan);
    }

    @Transactional
    public void returnBook(Long loanId) {

        User currentUser = currentUserService.getCurrentUser();

        Loan foundLoan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId));

        if (!foundLoan.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {

            throw new AccessDeniedException("You cannot access another user's loan");
        }

        if (foundLoan.isReturned()) {
            throw new LoanAlreadyReturnedException("Loan already returned at id: " + loanId);
        }

        Book book = foundLoan.getBook();

        foundLoan.setReturned(true);
        foundLoan.setReturnedAt(LocalDateTime.now());

        book.setAvailable(true);
    }
    @Transactional(readOnly = true)
    public Page<LoanResponseDTO> viewMyLoans(Pageable pageable) {

        User currentUser = currentUserService.getCurrentUser();

        return loanRepository.findAllByUserId(currentUser.getId(), pageable)
                .map(this::mapToLoanResponseDTO);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public Page<LoanResponseDTO> viewAllById(Long id, Pageable pageable) {

        Page<LoanResponseDTO> foundLoan = loanRepository.findAllByUserId(id, pageable).map(this::mapToLoanResponseDTO);
        if (foundLoan.isEmpty()) throw new LoanNotFoundException(id);
        return foundLoan;
    }
}

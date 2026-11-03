package org.example.library_management.Service;

import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Entity.Loan;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.*;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    public LoanService(LoanRepository loanRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }
    LoanResponseDTO mapToLoanResponseDTO(Loan loan){
        return new LoanResponseDTO(loan.getId(),loan.getUser().getId(),loan.getBook().getId(),loan.getBorrowedAt(),loan.getReturnedAt(),loan.isReturned());
    }
    @Transactional
    public LoanResponseDTO borrowBook(LoanRequestDTO loan){
        User user = userRepository.findById(loan.getUser_id()).orElseThrow(()->new UserNotFoundException(loan.getUser_id()));
        Book book= bookRepository.findById(loan.getBook_id()).orElseThrow(()-> new BookNotFoundException(loan.getBook_id()));
        if(!book.isAvailable()) throw new BookNotAvailableException(book.getId());
        if(loanRepository.findTotalLoansByIdAndActivity(user.getId(),false)>=2)throw new ActiveLoanException("User has too many Active Loans");
        Loan saveLoan = new Loan();
        saveLoan.setBorrowedAt(LocalDateTime.now());
        saveLoan.setBook(book);
        saveLoan.setUser(user);
        saveLoan.setReturned(false);
        loanRepository.save(saveLoan);
        book.setAvailable(false);
        bookRepository.save(book);
        return mapToLoanResponseDTO(saveLoan);
    }
    @Transactional
    public void returnBook(Long loanId){
        Loan foundLoan = loanRepository.findById(loanId).orElseThrow(()->new LoanNotFoundException(loanId));
        if(foundLoan.isReturned())throw new LoanAlreadyReturnedException("Loan already returned at id:"+loanId);
        foundLoan.setReturnedAt(LocalDateTime.now());
        foundLoan.setReturned(true);
        loanRepository.save(foundLoan);
        Book book = foundLoan.getBook();
        book.setAvailable(true);
        bookRepository.save(book);

    }

    public Page<LoanResponseDTO> viewAllById(Long id, Pageable pageable) {

        Page<LoanResponseDTO> foundLoan = loanRepository.findAllByUserId(id,pageable).map(this::mapToLoanResponseDTO);
        if (foundLoan.isEmpty())throw new LoanNotFoundException(id);
        return foundLoan;
    }
}

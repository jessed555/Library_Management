package org.example.library_management.Controller;


import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Service.LoanService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }
    @PostMapping("/borrow")
    public ResponseEntity<LoanResponseDTO> addLoan(@RequestBody @Valid LoanRequestDTO loanRequestDTO){
        log.info("add Loan request received");
        LoanResponseDTO response = loanService.borrowBook(loanRequestDTO);
        log.info("Loan successfully added");
        return ResponseEntity.status(201).body(response);
    }
    @PutMapping("/return/{loanId}")
    public ResponseEntity<Void> returnLoan(@PathVariable Long loanId){
        log.info("return book for id:{}",loanId);
        loanService.returnBook(loanId);
        log.info("book successfully returned for it:{}",loanId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/viewMyLoans")
    public ResponseEntity<Page<LoanResponseDTO>> viewMyLoans(Pageable pageable){
        log.info("Request to view user loans (page: {}, size: {})",
                pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok().body(loanService.viewMyLoans(pageable));
    }



}

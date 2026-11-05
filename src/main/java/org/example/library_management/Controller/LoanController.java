package org.example.library_management.Controller;


import jakarta.validation.Valid;
import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Service.LoanService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }
    @PostMapping("/borrow")
    public ResponseEntity<LoanResponseDTO> addLoan(@RequestBody @Valid LoanRequestDTO loanRequestDTO){
        return ResponseEntity.status(201).body(loanService.borrowBook(loanRequestDTO));
    }
    @PutMapping("/return/{loanId}")
    public ResponseEntity<Void> returnLoan(@PathVariable Long loanId){
        loanService.returnBook(loanId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/viewMyLoans")
    public ResponseEntity<Page<LoanResponseDTO>> viewMyLoans(Pageable pageable){
        return ResponseEntity.ok().body(loanService.viewMyLoans(pageable));
    }



}

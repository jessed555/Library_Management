package org.example.library_management.Controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.LoanRequestDTO;
import org.example.library_management.DTO.LoanResponseDTO;
import org.example.library_management.Service.LoanService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Loans", description = "Borrow and return books")
@Slf4j
@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }
    @Operation(summary = "Borrow a book", description = "You can have 2 books on loan at a time.")
    @ApiResponse(responseCode = "201", description = "Book borrowed")
    @ApiResponse(responseCode = "400", description = "Invalid book id", content = @Content)
    @ApiResponse(responseCode = "404", description = "Book not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "The book is on loan, you already have 2 loans, or another request changed the same data at the same time", content = @Content)
    @PostMapping
    public ResponseEntity<LoanResponseDTO> addLoan(@RequestBody @Valid LoanRequestDTO loanRequestDTO){
        log.info("add Loan request received");
        LoanResponseDTO response = loanService.borrowBook(loanRequestDTO);
        log.info("Loan successfully added");
        return ResponseEntity.status(201).body(response);
    }
    @Operation(summary = "Return a book", description = "You can return your own loans. Admins can return any loan.")
    @ApiResponse(responseCode = "204", description = "Book returned")
    @ApiResponse(responseCode = "400", description = "The id is not a number", content = @Content)
    @ApiResponse(responseCode = "403", description = "This loan belongs to someone else", content = @Content)
    @ApiResponse(responseCode = "404", description = "Loan not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "The book was already returned", content = @Content)
    @PutMapping("/{loanId}/return")
    public ResponseEntity<Void> returnLoan(@PathVariable Long loanId){
        log.info("return book for loan id:{}",loanId);
        loanService.returnBook(loanId);
        log.info("book successfully returned for loan id:{}",loanId);
        return ResponseEntity.noContent().build();
    }
    @Operation(summary = "List my loans", description = "Includes loans that were already returned.")
    @ApiResponse(responseCode = "200", description = "One page of your loans")
    @ApiResponse(responseCode = "400", description = "Unknown sort field", content = @Content)
    @GetMapping("/me")
    public ResponseEntity<Page<LoanResponseDTO>> viewMyLoans(@ParameterObject Pageable pageable){
        log.info("Request to view user loans (page: {}, size: {})",
                pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok().body(loanService.viewMyLoans(pageable));
    }
}

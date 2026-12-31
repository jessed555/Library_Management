package org.example.library_management.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Service.BookService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Tag(name = "Books", description = "Everyone can read books. Only admins can change them")
@Slf4j
@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "Search books", description = "Every filter is optional and they are combined with AND. Author and title match any part of the text and ignore upper/lower case.")
    @ApiResponse(responseCode = "200", description = "Matching books")
    @ApiResponse(responseCode = "400", description = "Invalid filter or unknown sort field", content = @Content)
    @GetMapping("/search")
    public ResponseEntity<Page<BookResponseDTO>> searchBook(@RequestParam(required = false) String author,
                                                           @RequestParam(required = false) String title,
                                                           @RequestParam(required = false) Boolean available,
                                                           @RequestParam(required = false) Integer year,
                                                           @ParameterObject Pageable pageable) {
        log.debug("Book search request author='{}', title='{}', available={}, year={}, pageable={}",
                author, title, available, year, pageable);

        Page<BookResponseDTO> response = bookService.search(author, title, available, year, pageable);

        log.info("Book search completed: totalElements={}, totalPages={}, pageable={}",
                response.getTotalElements(), response.getTotalPages(), pageable);

        return ResponseEntity.ok().body(response);
    }

    @Operation(summary = "Find books whose title starts with a word")
    @ApiResponse(responseCode = "200", description = "Matching books")
    @ApiResponse(responseCode = "400", description = "Unknown sort field", content = @Content)
    @GetMapping("/startsWith/{word}")
    public ResponseEntity<Page<BookResponseDTO>> findByStartsWith(@PathVariable String word, @ParameterObject Pageable pageable) {
        log.debug("Find books startsWith request word='{}', pageable={}", word, pageable);

        Page<BookResponseDTO> response = bookService.findByStartsWith(word, pageable);

        log.info("Find books startsWith completed word='{}': totalElements={}, totalPages={}",
                word, response.getTotalElements(), response.getTotalPages());

        return ResponseEntity.ok().body(response);
    }

    @Operation(summary = "List all books")
    @ApiResponse(responseCode = "200", description = "One page of books")
    @ApiResponse(responseCode = "400", description = "Unknown sort field", content = @Content)
    @GetMapping
    public ResponseEntity<Page<BookResponseDTO>> getAllBook(@ParameterObject Pageable pageable) {
        log.debug("Get all books request pageable={}", pageable);

        Page<BookResponseDTO> response = bookService.getAllBooks(pageable);

        log.info("Get all books completed: totalElements={}, totalPages={}, pageable={}",
                response.getTotalElements(), response.getTotalPages(), pageable);

        return ResponseEntity.ok().body(response);
    }

    @Operation(summary = "Get one book")
    @ApiResponse(responseCode = "200", description = "The book")
    @ApiResponse(responseCode = "400", description = "The id is not a number", content = @Content)
    @ApiResponse(responseCode = "404", description = "Book not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable long id) {
        log.debug("Get book by id request id={}", id);

        BookResponseDTO response = bookService.getBookById(id);

        log.info("Get book by id completed id={}", id);

        return ResponseEntity.ok().body(response);
    }

    @Operation(summary = "Add a book (admin)")
    @ApiResponse(responseCode = "201", description = "Book added")
    @ApiResponse(responseCode = "400", description = "Invalid book details", content = @Content)
    @ApiResponse(responseCode = "403", description = "Only admins can do this", content = @Content)
    @ApiResponse(responseCode = "409", description = "Another book has this ISBN", content = @Content)
    @PostMapping
    public ResponseEntity<BookResponseDTO> addBook(@RequestBody @Valid BookRequestDTO newBook) {
        log.info("Add book request received");

        BookResponseDTO response = bookService.addBook(newBook);

        log.info("Add book completed successfully");

        return ResponseEntity.status(201).body(response);
    }

    @Operation(summary = "Update a book (admin)", description = "Replaces the title, author, ISBN and year. It does not change whether the book is available.")
    @ApiResponse(responseCode = "200", description = "Book updated")
    @ApiResponse(responseCode = "400", description = "Invalid book details", content = @Content)
    @ApiResponse(responseCode = "403", description = "Only admins can do this", content = @Content)
    @ApiResponse(responseCode = "404", description = "Book not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Another book has this ISBN", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<BookResponseDTO> updateBook(@PathVariable long id, @RequestBody @Valid BookRequestDTO updateBook) {
        log.info("Update book request received id={}", id);

        BookResponseDTO response = bookService.updateBook(id, updateBook);

        log.info("Update book completed successfully id={}", id);

        return ResponseEntity.ok().body(response);
    }

    @Operation(summary = "Delete a book (admin)")
    @ApiResponse(responseCode = "204", description = "Book deleted")
    @ApiResponse(responseCode = "400", description = "The id is not a number", content = @Content)
    @ApiResponse(responseCode = "403", description = "Only admins can do this", content = @Content)
    @ApiResponse(responseCode = "404", description = "Book not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "The book has loans, including returned ones", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeBook(@PathVariable long id) {
        log.info("Delete book request received id={}", id);

        bookService.deleteBook(id);

        log.info("Delete book completed successfully id={}", id);

        return ResponseEntity.noContent().build();
    }
}

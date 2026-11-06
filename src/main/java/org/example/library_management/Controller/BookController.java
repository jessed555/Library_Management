package org.example.library_management.Controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/search")
    public ResponseEntity<Page<BookResponseDTO>> searchBook(@RequestParam(required = false) String author,
                                                           @RequestParam(required = false) String title,
                                                           @RequestParam(required = false) Boolean available,
                                                           @RequestParam(required = false) Integer year,
                                                           Pageable pageable) {
        log.debug("Book search request author='{}', title='{}', available={}, year={}, pageable={}",
                author, title, available, year, pageable);

        Page<BookResponseDTO> response = bookService.search(author, title, available, year, pageable);

        log.info("Book search completed: totalElements={}, totalPages={}, pageable={}",
                response.getTotalElements(), response.getTotalPages(), pageable);

        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/startsWith/{word}")
    public ResponseEntity<Page<BookResponseDTO>> findByStartsWith(@PathVariable String word, Pageable pageable) {
        log.debug("Find books startsWith request word='{}', pageable={}", word, pageable);

        Page<BookResponseDTO> response = bookService.findByStartsWith(word, pageable);

        log.info("Find books startsWith completed word='{}': totalElements={}, totalPages={}",
                word, response.getTotalElements(), response.getTotalPages());

        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/author/{author}")
    public ResponseEntity<Page<BookResponseDTO>> getByAuthor(@PathVariable String author, Pageable pageable) {
        log.debug("Find books by author request author='{}', pageable={}", author, pageable);

        Page<BookResponseDTO> response = bookService.findByAuthor(author, pageable);

        log.info("Find books by author completed author='{}': totalElements={}, totalPages={}",
                author, response.getTotalElements(), response.getTotalPages());

        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/available")
    public ResponseEntity<Page<BookResponseDTO>> getAllAvailable(Pageable pageable) {
        log.debug("Get all available books request pageable={}", pageable);

        Page<BookResponseDTO> response = bookService.getAllAvailable(pageable);

        log.info("Get all available books completed: totalElements={}, totalPages={}, pageable={}",
                response.getTotalElements(), response.getTotalPages(), pageable);

        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/year/{year}")
    public ResponseEntity<Page<BookResponseDTO>> getByYear(@PathVariable int year, Pageable pageable) {
        log.debug("Find books by year request year={}, pageable={}", year, pageable);

        Page<BookResponseDTO> response = bookService.getByYear(year, pageable);

        log.info("Find books by year completed year={}: totalElements={}, totalPages={}",
                year, response.getTotalElements(), response.getTotalPages());

        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/getAll")
    public ResponseEntity<Page<BookResponseDTO>> getAllBook(Pageable pageable) {
        log.debug("Get all books request pageable={}", pageable);

        Page<BookResponseDTO> response = bookService.getAllBooks(pageable);

        log.info("Get all books completed: totalElements={}, totalPages={}, pageable={}",
                response.getTotalElements(), response.getTotalPages(), pageable);

        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable long id) {
        log.debug("Get book by id request id={}", id);

        BookResponseDTO response = bookService.getBookById(id);

        log.info("Get book by id completed id={}", id);

        return ResponseEntity.ok().body(response);
    }

    @PostMapping
    public ResponseEntity<BookResponseDTO> addBook(@RequestBody @Valid BookRequestDTO newBook) {
        log.info("Add book request received");

        BookResponseDTO response = bookService.addBook(newBook);

        log.info("Add book completed successfully");

        return ResponseEntity.ok().body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookResponseDTO> updateBook(@PathVariable long id, @RequestBody @Valid BookRequestDTO updateBook) {
        log.info("Update book request received id={}", id);

        BookResponseDTO response = bookService.updateBook(id, updateBook);

        log.info("Update book completed successfully id={}", id);

        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeBook(@PathVariable long id) {
        log.info("Delete book request received id={}", id);

        bookService.deleteBook(id);

        log.info("Delete book completed successfully id={}", id);

        return ResponseEntity.noContent().build();
    }
}

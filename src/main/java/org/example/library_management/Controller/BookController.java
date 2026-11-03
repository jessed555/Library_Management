package org.example.library_management.Controller;

import jakarta.validation.Valid;
import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    @GetMapping("/search")
    public ResponseEntity<Page<BookResponseDTO>> searchBook(@RequestParam(required = false)String author,
                                                            @RequestParam(required = false)String title,
                                                            @RequestParam(required = false)Boolean available,
                                                            @RequestParam(required = false)Integer year,
                                                            Pageable pageable){
        return ResponseEntity.ok().body(bookService.search(author,title,available,year,pageable));
    }
    @GetMapping("/startsWith/{word}")
    public ResponseEntity<Page<BookResponseDTO>> findByStartsWith(@PathVariable String word,Pageable pageable){
        return ResponseEntity.ok().body(bookService.findByStartsWith(word,pageable));
    }

    @GetMapping("/author/{author}")
    public ResponseEntity<Page<BookResponseDTO>> getByAuthor(@PathVariable String author,Pageable pageable){
        return ResponseEntity.ok().body(bookService.findByAuthor(author,pageable));
    }
    @GetMapping("/available")
    public ResponseEntity<Page<BookResponseDTO>> getAllAvailable(Pageable pageable){
        return ResponseEntity.ok().body(bookService.getAllAvailable(pageable));
    }
    @GetMapping("/year/{year}")
    public ResponseEntity<Page<BookResponseDTO>> getByYear(@PathVariable int year,Pageable pageable){
        return ResponseEntity.ok().body(bookService.getByYear(year,pageable));
    }
    @GetMapping("/getAll")
    public ResponseEntity<Page<BookResponseDTO>> getAllBook(Pageable pageable){
        return ResponseEntity.ok().body(bookService.getAllBooks(pageable));
    }
    @GetMapping("/{id}")
    public ResponseEntity<BookResponseDTO> getBookById(@PathVariable long id){
        return ResponseEntity.ok().body(bookService.getBookById(id));
    }
    @PostMapping
    public ResponseEntity<BookResponseDTO> addBook(@RequestBody @Valid BookRequestDTO newBook){
        return ResponseEntity.ok().body(bookService.addBook(newBook));
    }
    @PutMapping("/{id}")
    public ResponseEntity<BookResponseDTO> updateBook(@PathVariable long id, @RequestBody @Valid BookRequestDTO updateBook){
        return ResponseEntity.ok().body(bookService.updateBook(id,updateBook));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeBook(@PathVariable long id){
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}

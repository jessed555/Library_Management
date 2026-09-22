package org.example.library_management;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Exception.DuplicateISBNException;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {
    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Mock
    Pageable pageable;

    @Test
    void getBookById_success() {
        //arrange
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setIsbn("1234567890");
        book.setPublishedYear(2022);
        book.setAvailable(true);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        //act
        BookResponseDTO returnBook = bookService.getBookById(1L);
        //assert
        assertEquals(1L, returnBook.getId());
        assertEquals("Test Book", returnBook.getTitle());
        assertEquals("Test Author", returnBook.getAuthor());
        assertEquals("1234567890", returnBook.getIsbn());
        assertEquals(2022, returnBook.getPublishedYear());
        assertTrue(returnBook.isAvailable());
    }
    @Test
    void getBookById_Failure() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> bookService.getBookById(1L));
    }
    @Test
    void addBook_ShouldCreateBook_WhenRequestIsValid(){
        BookRequestDTO newBook = new BookRequestDTO("Test Title", "Test Author", "1234567890", 2022);
        Book book = new Book();
        book.setIsbn("1234567890");
        book.setAuthor("Test Author");
        book.setTitle("Test Title");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));
        BookResponseDTO returnBook = bookService.addBook(newBook);
        assertEquals("1234567890", returnBook.getIsbn());
    }
    @Test
    void addBook_ShouldThrowException_WhenBookIsAlreadyExist(){
        BookRequestDTO newBook = new BookRequestDTO("Test Title", "Test Author", "1234567890", 2022);
        when(bookRepository.existsByIsbn("1234567890")).thenReturn(true);
        assertThrows(DuplicateISBNException.class, () -> bookService.addBook(newBook));
    }
    @Test
    void updateBook_shouldUpdateBook_whenBookExists(){
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Old Title");
        book.setAuthor("Old Author");
        book.setIsbn("1234567890");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        BookRequestDTO bookRequestDTO = new BookRequestDTO("Test Title", "Test Author", "1234567890", 2022);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        BookResponseDTO returnBook = bookService.updateBook(1L, bookRequestDTO);
        assertEquals("Test Title", returnBook.getTitle());
        assertEquals("Test Author", returnBook.getAuthor());
        assertEquals("1234567890", returnBook.getIsbn());
        assertEquals(2022, returnBook.getPublishedYear());
    }
    @Test
    void updateBook_shouldThrowException_whenBookDoesNotExist(){
        BookRequestDTO book = new  BookRequestDTO("Test Title", "Test Author", "1234567890", 2022);
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> bookService.updateBook(1L, book));
    }
    @Test
    void deleteBook_shouldDeleteBook_whenBookExists(){
        Book book = new  Book();
        book.setId(1L);
        book.setIsbn("1234567890");
        book.setAuthor("Test Author");
        book.setPublishedYear(2022);
        book.setAvailable(true);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        assertDoesNotThrow(() ->bookService.deleteBook(1L));
        verify(bookRepository).delete(book);
    }
    @Test
    void deleteBook_shouldThrowException_whenBookDoesNotExist(){
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.deleteBook(1L));
    }
    @Test
    void getAllBooks_shouldReturnPagedBooks(){
        Book book = new  Book();
        book.setId(1L);
        book.setIsbn("1234567890");
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        Book bookTwo = new  Book();
        bookTwo.setId(2L);
        bookTwo.setIsbn("1234567891");
        book.setTitle("Test Title2");
        bookTwo.setAuthor("Test Author2");
        bookTwo.setPublishedYear(2022);
        bookTwo.setAvailable(true);
        List<Book> books = new ArrayList<>();
        books.add(book);
        books.add(bookTwo);
        Page<Book> bookPage = new PageImpl<>(books);

        when(bookRepository.findAll(any(Pageable.class))).thenReturn(bookPage);
        Page<BookResponseDTO> result = bookService.getAllBooks(pageable);
        assertEquals(2, result.getContent().size());
        assertEquals("Test Title2", result.getContent().get(0).getTitle());

    }
    @Test
    void search_shouldReturnAllBooks_whenNoFiltersProvided(){
        Book book = new  Book();
        book.setId(1L);
        book.setIsbn("1234567890");
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        Book bookTwo = new  Book();
        bookTwo.setId(2L);
        bookTwo.setIsbn("1234567891");
        book.setTitle("Test Title2");
        bookTwo.setAuthor("Test Author2");
        bookTwo.setPublishedYear(2022);
        bookTwo.setAvailable(true);
        List<Book> books = new ArrayList<>();
        books.add(book);
        books.add(bookTwo);
        Page<Book> bookPage = new PageImpl<>(books);

        when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
        Page<BookResponseDTO> result = bookService.search(null,null,null,null,pageable);

        assertEquals(2, result.getContent().size());
    }
    @Test
    void search_shouldFilterBySingleCriteria(){
        Book book = new  Book();
        book.setId(1L);
        book.setIsbn("1234567890");
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        List<Book> books = new ArrayList<>();
        books.add(book);

        Page<Book> bookPage = new PageImpl<>(books);

        when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
        Page<BookResponseDTO> result = bookService.search("Test Author",null,null,null,pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Test Author", result.getContent().get(0).getAuthor());
    }
    @Test
    void search_shouldCombineMultipleFilters(){
        Book book = new  Book();
        book.setId(1L);
        book.setIsbn("1234567890");
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        book.setPublishedYear(2022);
        book.setAvailable(true);
        List<Book> books = new ArrayList<>();
        books.add(book);

        Page<Book> bookPage = new PageImpl<>(books);

        when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
        Page<BookResponseDTO> result = bookService.search("Test Author","Test Title",null,null,pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Test Author", result.getContent().get(0).getAuthor());
        assertEquals("Test Title", result.getContent().get(0).getTitle());
    }
    @Test
    void search_shouldHandleAvailableFalse(){
        Book book = new  Book();
        book.setId(1L);
        book.setIsbn("1234567890");
        book.setTitle("Test Title");
        book.setAuthor("Test Author");
        book.setPublishedYear(2022);
        book.setAvailable(false);
        List<Book> books = new ArrayList<>();
        books.add(book);

        Page<Book> bookPage = new PageImpl<>(books);

        when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
        Page<BookResponseDTO> result = bookService.search(null,null,false,null,pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Test Author", result.getContent().get(0).getAuthor());
        assertEquals("Test Title", result.getContent().get(0).getTitle());
        assertFalse(result.getContent().get(0).isAvailable());
    }


}
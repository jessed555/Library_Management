package org.example.library_management.Service;

import org.example.library_management.DTO.BookRequestDTO;
import org.example.library_management.DTO.BookResponseDTO;
import org.example.library_management.Entity.Book;
import org.example.library_management.Exception.BookNotFoundException;
import org.example.library_management.Exception.DuplicateISBNException;
import org.example.library_management.Exception.HasLoansException;
import org.example.library_management.Repository.BookRepository;
import org.example.library_management.Repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Search filters are tested against a real database in BookSpecificationTest: a mocked repository ignores them. */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    @Mock
    private BookRepository bookRepository;
    @Mock
    private LoanRepository loanRepository;
    @InjectMocks
    private BookService bookService;

    private final Pageable pageable = PageRequest.of(0, 10);

    private Book newBook(Long id, String title) {
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setAuthor("Old Author");
        book.setIsbn("1234567890");
        book.setPublishedYear(2000);
        book.setAvailable(true);
        return book;
    }

    private BookRequestDTO request() {
        return new BookRequestDTO("New Title", "New Author", "0987654321", 2022);
    }

    @Test
    void getBookById_mapsEveryField() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(newBook(1L, "Test Book")));

        BookResponseDTO book = bookService.getBookById(1L);

        assertEquals(1L, book.getId());
        assertEquals("Test Book", book.getTitle());
        assertEquals("Old Author", book.getAuthor());
        assertEquals("1234567890", book.getIsbn());
        assertEquals(2000, book.getPublishedYear());
        assertTrue(book.isAvailable());
    }

    @Test
    void getBookById_notFound_throws() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(1L));
    }

    @Test
    void getAllBooks_returnsPage() {
        when(bookRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(newBook(1L, "First"), newBook(2L, "Second")), pageable, 2));

        Page<BookResponseDTO> result = bookService.getAllBooks(pageable);

        assertEquals(List.of("First", "Second"), result.map(BookResponseDTO::getTitle).getContent());
        assertEquals(2, result.getTotalElements());
    }

    @Test
    void addBook_savesAnAvailableBook() {
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        bookService.addBook(request());

        ArgumentCaptor<Book> saved = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(saved.capture());
        assertEquals("New Title", saved.getValue().getTitle());
        assertEquals("New Author", saved.getValue().getAuthor());
        assertEquals("0987654321", saved.getValue().getIsbn());
        assertEquals(2022, saved.getValue().getPublishedYear());
        assertTrue(saved.getValue().isAvailable());
        assertNotNull(saved.getValue().getCreatedAt());
    }

    @Test
    void addBook_duplicateIsbn_throwsAndSavesNothing() {
        when(bookRepository.existsByIsbn("0987654321")).thenReturn(true);

        assertThrows(DuplicateISBNException.class, () -> bookService.addBook(request()));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBook_changesDetailsButNotAvailability() {
        Book book = newBook(1L, "Old Title");
        book.setAvailable(false);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookResponseDTO result = bookService.updateBook(1L, request());

        assertEquals("New Title", result.getTitle());
        assertEquals("New Author", result.getAuthor());
        assertEquals("0987654321", result.getIsbn());
        assertEquals(2022, result.getPublishedYear());
        assertFalse(result.isAvailable(), "editing a book that is on loan must not make it available");
    }

    @Test
    void updateBook_isbnUsedByAnotherBook_throws() {
        when(bookRepository.existsByIsbnAndIdNot("0987654321", 1L)).thenReturn(true);

        assertThrows(DuplicateISBNException.class, () -> bookService.updateBook(1L, request()));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBook_notFound_throws() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.updateBook(1L, request()));
    }

    @Test
    void deleteBook_withoutLoans_deletes() {
        Book book = newBook(1L, "Test Book");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.existsByBookId(1L)).thenReturn(false);

        bookService.deleteBook(1L);

        verify(bookRepository).delete(book);
    }

    @Test
    void deleteBook_withLoans_throwsAndDeletesNothing() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(newBook(1L, "Test Book")));
        when(loanRepository.existsByBookId(1L)).thenReturn(true);

        assertThrows(HasLoansException.class, () -> bookService.deleteBook(1L));
        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void deleteBook_notFound_throws() {
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.deleteBook(1L));
    }
}

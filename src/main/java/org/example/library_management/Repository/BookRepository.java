package org.example.library_management.Repository;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.example.library_management.Entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book,Long> , JpaSpecificationExecutor<Book> {

     Page<Book> findByAuthor(String author,Pageable pageable);
     Page<Book> findByTitle (String title,Pageable pageable);
     Page<Book> findAllByAvailableIsTrue(Pageable pageable);
     Page<Book> findByPublishedYear(int year,Pageable pageable);
     boolean existsByIsbn(String isbn);
     @Query("SELECT b FROM  Book b WHERE b.title LIKE CONCAT(:title, '%')")
     Page<Book> findByTitleStartsWith(@Param("title") String title, Pageable pageable);
     boolean existsByIsbnAndIdNot(String isbn,Long id);

}

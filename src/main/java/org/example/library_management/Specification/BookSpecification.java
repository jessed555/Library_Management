package org.example.library_management.Specification;

import org.example.library_management.Entity.Book;
import org.springframework.data.jpa.domain.Specification;

public class BookSpecification {
    public static Specification<Book> findByAuthor(String author){
        return (root,query,cb)->cb.like(root.get("author"),"%"+author+"%");
    }
    public static Specification<Book> findByTitleContains(String title){
        return (root,query,cb)->cb.like(root.get("title"),"%"+title+"%");
    }
    public static Specification<Book> isAvailable(Boolean available){
        return (root,query,cb)->cb.equal(root.get("available"),available);
    }
    public static Specification<Book> findByPublishedYear(int year){
        return (root,query,cb)->cb.equal(root.get("publishedYear"),year);
    }
}

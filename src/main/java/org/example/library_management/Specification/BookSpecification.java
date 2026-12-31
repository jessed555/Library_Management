package org.example.library_management.Specification;

import org.example.library_management.Entity.Book;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class BookSpecification {
    public static Specification<Book> findByAuthor(String author){
        return containsIgnoreCase("author", author);
    }
    public static Specification<Book> findByTitleContains(String title){
        return containsIgnoreCase("title", title);
    }
    public static Specification<Book> isAvailable(Boolean available){
        return (root,query,cb)->cb.equal(root.get("available"),available);
    }
    public static Specification<Book> findByPublishedYear(int year){
        return (root,query,cb)->cb.equal(root.get("publishedYear"),year);
    }
    private static Specification<Book> containsIgnoreCase(String field, String text){
        return (root,query,cb)->cb.like(cb.lower(root.get(field)),"%"+text.toLowerCase(Locale.ROOT)+"%");
    }
}

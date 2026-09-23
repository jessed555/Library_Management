package org.example.library_management.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String title;
    String author;
    String isbn;
    @Column(name = "published_year")
    int publishedYear;

    boolean available;
    @Column(name = "created_at")
    LocalDateTime createdAt;
}

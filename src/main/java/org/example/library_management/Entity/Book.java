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
    private Long id;
    private String title;
    private String author;
    private String isbn;
    @Column(name = "published_year")
    private int publishedYear;

    private boolean available;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Version
    private long version;
}

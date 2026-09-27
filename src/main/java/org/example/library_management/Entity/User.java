package org.example.library_management.Entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.library_management.Config.Role;


import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    private String email;
    private String password;
    @Enumerated(EnumType.STRING)
    private Role role;
    private LocalDateTime createdAt;

}

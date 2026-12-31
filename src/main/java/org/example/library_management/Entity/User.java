package org.example.library_management.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.library_management.Config.Role;

import java.time.LocalDateTime;
import java.util.Locale;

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

    @Version
    private long version;

    public void setEmail(String email) {
        this.email = normalizeEmail(email);
    }

    /** Emails are stored and looked up in lowercase so that A@x.com and a@x.com are the same account. */
    public static String normalizeEmail(String email) {
        return email == null ? null : email.toLowerCase(Locale.ROOT);
    }
}

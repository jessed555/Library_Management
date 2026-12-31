package org.example.library_management.Repository;

import jakarta.persistence.LockModeType;
import org.example.library_management.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    /**
     * Loads the user and increases their version when the transaction commits. If the same user borrows
     * twice at the same time, the second commit fails, so both requests cannot slip past the loan limit.
     */
    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForBorrowing(@Param("id") Long id);
}

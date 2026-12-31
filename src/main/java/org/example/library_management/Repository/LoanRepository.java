package org.example.library_management.Repository;

import org.example.library_management.Entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    @Query("SELECT COUNT (l) FROM Loan l WHERE l.returned = :returned and l.user.id=:id")
    int findTotalLoansByIdAndActivity(@Param("id") Long id, @Param("returned") boolean returned);

    Page<Loan> findAllByUserId(Long userId, Pageable pageable);

    boolean existsByBookId(Long bookId);

    boolean existsByUserId(Long userId);
}

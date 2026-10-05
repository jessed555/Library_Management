package org.example.library_management.Repository;

import org.example.library_management.Entity.Loan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    @Query("SELECT COUNT (l) FROM Loan l WHERE l.returned = :returned and l.user.id=:id")
    int findTotalLoansByIdAndActivity(@Param("id")Long id,@Param("returned") boolean returned);
//    @Query("SELECT l FROM Loan l WHERE l.user.id = :userId AND l.book.id = :bookId")
//    List<Loan> findByUserIdAndBookId(@Param("userId")Long userId, @Param("bookId")Long bookId);

}

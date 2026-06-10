package com.ug.library.repository;

import com.ug.library.entity.Loan;
import com.ug.library.entity.LoanStatus;
import com.ug.library.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUser(User user);
    List<Loan> findByUserAndStatus(User user, LoanStatus status);
    long countByUserAndStatus(User user, LoanStatus status);
    List<Loan> findByStatus(LoanStatus status);
}

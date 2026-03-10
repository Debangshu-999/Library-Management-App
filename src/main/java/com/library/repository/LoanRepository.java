package com.library.repository;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.book = :book AND l.member = :member AND l.returned = false")
    boolean existsActiveLoanForBookAndMember(@Param("book") Book book, @Param("member") Member member);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.member = :member AND l.returned = false")
    long countActiveLoansForMember(@Param("member") Member member);
}

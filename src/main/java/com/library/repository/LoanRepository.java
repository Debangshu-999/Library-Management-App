package com.library.repository;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.book = :book AND l.member = :member AND l.returned = false")
    boolean existsActiveLoanForBookAndMember(@Param("book") Book book, @Param("member") Member member);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.member = :member AND l.returned = false")
    long countActiveLoansForMember(@Param("member") Member member);

    // Blocks new loans if member has any returned loan with unpaid penalty
    @Query("SELECT COUNT(l) > 0 FROM Loan l WHERE l.member = :member AND l.penaltyAmount > 0 AND l.penaltyPaid = false")
    boolean hasUnpaidPenalty(@Param("member") Member member);

    // Used by scheduler — finds active loans due on a specific date
    @Query("SELECT l FROM Loan l WHERE l.returned = false AND l.dueDate = :date")
    List<Loan> findActiveLoansDueOn(@Param("date") LocalDate date);

    // Used by scheduler — finds all active overdue loans
    @Query("SELECT l FROM Loan l WHERE l.returned = false AND l.dueDate < :today")
    List<Loan> findAllOverdueLoans(@Param("today") LocalDate today);

    // Used by member notifications view — returns unpaid penalties for a member
    @Query("SELECT l FROM Loan l WHERE l.member.memberId = :memberId AND l.penaltyAmount > 0 AND l.penaltyPaid = false")
    List<Loan> findUnpaidPenaltiesByMember(@Param("memberId") Long memberId);
}

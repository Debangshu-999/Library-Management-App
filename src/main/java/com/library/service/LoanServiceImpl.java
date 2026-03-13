package com.library.service;

import com.library.exception.*;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    // Injected from application.properties — change penalty rate without recompiling
    @Value("${loan.penalty.per.day}")
    private int penaltyPerDay;

    public LoanServiceImpl(LoanRepository loanRepository,
                           BookRepository bookRepository,
                           MemberRepository memberRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public List<Loan> findAll() {
        return loanRepository.findAll();
    }

    @Override
    @Transactional
    public Loan borrowBook(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new BookUnavailableException(book.getTitle());
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        // Block borrow if member has any unpaid penalty from a previous loan
        if (loanRepository.hasUnpaidPenalty(member)) {
            throw new OutstandingPenaltyException(member.getName());
        }

        if (loanRepository.existsActiveLoanForBookAndMember(book, member)) {
            throw new DuplicateLoanException(member.getName(), book.getTitle());
        }

        if (loanRepository.countActiveLoansForMember(member) >= 2) {
            throw new MaxLoansExceededException(member.getName());
        }

        try {
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookRepository.save(book);
            // Loan constructor sets dueDate = loanDate + 14 days automatically
            Loan loan = new Loan(book, member, LocalDate.now());
            return loanRepository.save(loan);
        } catch (DataAccessException e) {
            throw new LoanCreationException(e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public Loan returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.isReturned()) {
            throw new InvalidLoanOperationException(loanId);
        }

        loan.setReturned(true);
        loan.setReturnDate(LocalDate.now());

        // Calculate penalty once at return time — fixed amount, does NOT change after this
        if (LocalDate.now().isAfter(loan.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now());
            loan.setPenaltyAmount(BigDecimal.valueOf(overdueDays * penaltyPerDay));
        }

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return loanRepository.save(loan);
    }

    // Admin marks penalty as paid — member can borrow again
    @Override
    @Transactional
    public Loan clearPenalty(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));
        loan.setPenaltyPaid(true);
        return loanRepository.save(loan);
    }

    // Member notifications view — loans with outstanding unpaid penalties
    @Override
    public List<Loan> getMyPenalties(Long memberId) {
        return loanRepository.findUnpaidPenaltiesByMember(memberId);
    }
}

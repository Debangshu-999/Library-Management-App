package com.library.service;

import com.library.model.Loan;
import java.util.List;

public interface LoanService {
    List<Loan> findAll();
    Loan borrowBook(Long bookId, Long memberId);
    Loan returnBook(Long loanId);
    Loan clearPenalty(Long loanId);
    List<Loan> getMyPenalties(Long memberId);
}

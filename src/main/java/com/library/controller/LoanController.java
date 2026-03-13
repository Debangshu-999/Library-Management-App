package com.library.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.library.model.Loan;
import com.library.model.User;
import com.library.service.LoanService;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public List<Loan> getAll() {
        return loanService.findAll();
    }

    @PostMapping
    public ResponseEntity<Loan> borrow(@RequestBody Map<String, Long> request) {
        Long bookId = request.get("bookId");
        Long memberId = request.get("memberId");
        return ResponseEntity.ok(loanService.borrowBook(bookId, memberId));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<Loan> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.returnBook(id));
    }

    // Member's notifications view — shows all loans with unpaid penalties on their account
    @GetMapping("/my-penalties")
    public ResponseEntity<List<Loan>> myPenalties(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(loanService.getMyPenalties(currentUser.getMember().getMemberId()));
    }

    // Admin clears a member's penalty — member can borrow again after this
    @PatchMapping("/{id}/clear-penalty")
    public ResponseEntity<Loan> clearPenalty(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.clearPenalty(id));
    }
}

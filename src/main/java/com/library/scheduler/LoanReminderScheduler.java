package com.library.scheduler;

import com.library.model.Loan;
import com.library.repository.LoanRepository;
import com.library.service.NotificationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

// Runs daily at 8:00 AM — checks loan due dates and sends email reminders.
// Each method queries the DB for loans matching a specific condition,
// then fires off an async email for each one via NotificationService.
@Component
public class LoanReminderScheduler {

    private final LoanRepository loanRepository;
    private final NotificationService notificationService;

    public LoanReminderScheduler(LoanRepository loanRepository,
                                  NotificationService notificationService) {
        this.loanRepository = loanRepository;
        this.notificationService = notificationService;
    }

    // Fires when dueDate is exactly 3 days away
    @Scheduled(cron = "0 0 8 * * *")
    public void remindDueIn3Days() {
        List<Loan> loans = loanRepository.findActiveLoansDueOn(LocalDate.now().plusDays(3));
        loans.forEach(loan -> notificationService.sendDueSoonReminder(loan, 3));
    }

    // Fires when dueDate is exactly 1 day away
    @Scheduled(cron = "0 0 8 * * *")
    public void remindDueIn1Day() {
        List<Loan> loans = loanRepository.findActiveLoansDueOn(LocalDate.now().plusDays(1));
        loans.forEach(loan -> notificationService.sendDueSoonReminder(loan, 1));
    }

    // Fires on the due date itself — last chance to return without penalty
    @Scheduled(cron = "0 0 8 * * *")
    public void remindDueToday() {
        List<Loan> loans = loanRepository.findActiveLoansDueOn(LocalDate.now());
        loans.forEach(loan -> notificationService.sendDueSoonReminder(loan, 0));
    }

    // Fires 1 day after due date — penalty has started accruing
    @Scheduled(cron = "0 0 8 * * *")
    public void notifyOneDayOverdue() {
        List<Loan> loans = loanRepository.findActiveLoansDueOn(LocalDate.now().minusDays(1));
        loans.forEach(loan -> notificationService.sendOverdueNotification(loan, 1));
    }

    // Fires 3 days after due date — $6 penalty warning
    @Scheduled(cron = "0 0 8 * * *")
    public void notifyThreeDaysOverdue() {
        List<Loan> loans = loanRepository.findActiveLoansDueOn(LocalDate.now().minusDays(3));
        loans.forEach(loan -> notificationService.sendOverdueNotification(loan, 3));
    }
}

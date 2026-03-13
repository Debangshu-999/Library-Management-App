package com.library.service;

import com.library.model.Loan;

public interface NotificationService {
    void sendDueSoonReminder(Loan loan, int daysUntilDue);
    void sendOverdueNotification(Loan loan, int daysOverdue);
}

package com.library.service;

import com.library.model.Loan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;

    @Value("${notification.from.email}")
    private String fromEmail;

    public NotificationServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // @Async: email sending runs on a background thread so the scheduler never blocks
    @Override
    @Async
    public void sendDueSoonReminder(Loan loan, int daysUntilDue) {
        String memberEmail = loan.getMember().getEmail();
        String bookTitle = loan.getBook().getTitle();
        String dueDate = loan.getDueDate().toString();

        String subject;
        String body;

        if (daysUntilDue == 0) {
            subject = "Library Reminder: Today is your last day to return \"" + bookTitle + "\"";
            body = "Dear " + loan.getMember().getName() + ",\n\n"
                    + "This is a reminder that your loan for \"" + bookTitle + "\" is due TODAY (" + dueDate + ").\n"
                    + "Please return it to avoid a $" + 2 + "/day overdue penalty.\n\n"
                    + "Library Management System";
        } else {
            subject = "Library Reminder: \"" + bookTitle + "\" due in " + daysUntilDue + " day(s)";
            body = "Dear " + loan.getMember().getName() + ",\n\n"
                    + "This is a friendly reminder that your loan for \"" + bookTitle + "\" is due on " + dueDate + " "
                    + "(" + daysUntilDue + " day(s) remaining).\n"
                    + "Please return it on time to avoid a $2/day overdue penalty.\n\n"
                    + "Library Management System";
        }

        send(memberEmail, subject, body);
    }

    @Override
    @Async
    public void sendOverdueNotification(Loan loan, int daysOverdue) {
        String memberEmail = loan.getMember().getEmail();
        String bookTitle = loan.getBook().getTitle();
        long penalty = (long) daysOverdue * 2;

        String subject = "Library Alert: \"" + bookTitle + "\" is " + daysOverdue + " day(s) overdue";
        String body = "Dear " + loan.getMember().getName() + ",\n\n"
                + "Your loan for \"" + bookTitle + "\" was due on " + loan.getDueDate() + " and is now "
                + daysOverdue + " day(s) overdue.\n"
                + "Current outstanding penalty: $" + penalty + "\n\n"
                + "Please return the book and contact the library to clear your penalty.\n"
                + "You will not be able to borrow new books until the penalty is cleared.\n\n"
                + "Library Management System";

        send(memberEmail, subject, body);
    }

    private void send(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}

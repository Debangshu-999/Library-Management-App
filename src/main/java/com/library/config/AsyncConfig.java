package com.library.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

// @EnableAsync  — allows @Async on methods (email sending runs on a background thread)
// @EnableScheduling — allows @Scheduled cron jobs (LoanReminderScheduler)
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {
}
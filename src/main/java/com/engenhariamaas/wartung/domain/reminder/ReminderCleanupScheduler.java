package com.engenhariamaas.wartung.domain.reminder;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class ReminderCleanupScheduler {

    private final ReminderRepository reminderRepository;
    private final ConfigurationService configurationService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void deleteOverdueReminders() {
        int deleteAfterDays = configurationService.getIntValue(ConfigNames.REMINDER_DELETE_AFTER_DAYS);
        LocalDate cutoffDate = LocalDate.now().minusDays(deleteAfterDays);
        reminderRepository.deleteOverdueNotDoneBefore(cutoffDate);
    }

}

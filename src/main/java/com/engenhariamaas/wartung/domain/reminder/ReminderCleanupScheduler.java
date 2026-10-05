package com.engenhariamaas.wartung.domain.reminder;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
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

        int deleted = reminderRepository.deleteOverdueNotDoneBefore(cutoffDate);

        // Exclusão automática e definitiva: sempre em INFO, com quantidade e critério.
        if (deleted > 0) {
            log.info("Reminder cleanup: {} overdue, uncompleted reminder(s) removed "
                            + "(due until {}, retention of {} days)",
                    deleted, cutoffDate, deleteAfterDays);
        } else {
            log.debug("Reminder cleanup: nothing to remove (due until {})", cutoffDate);
        }
    }

}

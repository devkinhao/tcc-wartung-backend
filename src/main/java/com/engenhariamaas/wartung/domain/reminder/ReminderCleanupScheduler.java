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

        // Exclusão automática e definitiva de dados do usuário: sempre registrada em
        // INFO, com quantidade e critério. É o que permite responder "para onde foram
        // meus lembretes?" depois do fato.
        if (deleted > 0) {
            log.info("Limpeza de lembretes: {} lembrete(s) vencido(s) e não concluído(s) removido(s) "
                            + "(vencimento até {}, retenção de {} dias)",
                    deleted, cutoffDate, deleteAfterDays);
        } else {
            log.debug("Limpeza de lembretes: nada a remover (vencimento até {})", cutoffDate);
        }
    }

}

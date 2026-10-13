package com.engenhariamaas.wartung.domain.user;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.ReminderRepository;
import com.engenhariamaas.wartung.domain.user.preference.PreferenceNames;
import com.engenhariamaas.wartung.domain.user.preference.UserPreference;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceRepository;
import com.engenhariamaas.wartung.infra.mail.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class InactivityNoticeScheduler {

    /** Dias sem acessar o sistema para o usuário receber o aviso por e-mail. */
    private static final int INACTIVITY_DAYS = 7;

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final InspectionRepository inspectionRepository;
    private final ReminderRepository reminderRepository;
    private final ConfigurationService configurationService;
    private final MailService mailService;

    /**
     * Roda 1 minuto após iniciar e de hora em hora, em vez de um horário fixo: o computador pode estar desligado
     * na hora marcada, e a condição depende só do estado (dias sem acessar e aviso ainda não enviado), então
     * qualquer rodada posterior recupera o aviso.
     */
    @Scheduled(initialDelay = 1, fixedRate = 60, timeUnit = TimeUnit.MINUTES)
    @Transactional
    public void notifyInactiveUsers() {

        if (configurationService.getValue(ConfigNames.MAIL_HOST).isBlank()) {
            log.debug("Inactivity notice: email settings are not configured");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        List<User> users = userRepository.findInactiveNotYetNotified(now.minusDays(INACTIVITY_DAYS));

        if (users.isEmpty()) {
            log.debug("Inactivity notice: no user to notify");
            return;
        }

        LocalDate today = now.toLocalDate();
        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        List<Inspection> inspections = inspectionRepository.findActiveForExpirationAlert(today.plusDays(alertDays));
        long expired = inspections.stream().filter(i -> i.getExpirationDate().isBefore(today)).count();
        long nearExpiration = inspections.size() - expired;
        int reminders = reminderRepository.findDueForAlert(
                today.plusDays(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS))).size();

        // Sem pendências o e-mail não dá motivo para voltar; sem marcar o aviso, ele sai quando surgir alguma.
        if (expired == 0 && nearExpiration == 0 && reminders == 0) {
            log.debug("Inactivity notice: {} inactive user(s), but nothing pending to report", users.size());
            return;
        }

        for (User user : users) {
            try {
                send(user, now, alertDays, expired, nearExpiration, reminders);
                user.setInactivityNoticeAt(now);
            } catch (Exception ex) {
                // Um destinatário com falha não impede os demais; sem marcar, a próxima rodada tenta de novo.
                log.error("Failed to send inactivity notice to user {}", user.getId(), ex);
            }
        }
    }

    private void send(User user, LocalDateTime now, int alertDays, long expired, long nearExpiration, int reminders) {
        String recipientName = user.getFullName() != null ? user.getFullName() : user.getUsername();
        String language = userPreferenceRepository.findByUserIdAndName(user.getId(), PreferenceNames.LANGUAGE)
                .map(UserPreference::getValue)
                .orElse(null);
        long daysAway = ChronoUnit.DAYS.between(
                user.getLastAccessAt() != null ? user.getLastAccessAt() : user.getCreatedAt(), now);

        InactivityNoticeEmail message = InactivityNoticeEmail.of(
                language, recipientName, daysAway, alertDays, expired, nearExpiration, reminders);

        mailService.send(user.getEmail(), message.subject(), message.body(), false);
    }
}

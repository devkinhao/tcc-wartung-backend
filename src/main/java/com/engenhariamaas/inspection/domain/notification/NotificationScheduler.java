package com.engenhariamaas.inspection.domain.notification;

import com.engenhariamaas.inspection.domain.config.ConfigNames;
import com.engenhariamaas.inspection.domain.config.ConfigurationService;
import com.engenhariamaas.inspection.domain.inspection.Inspection;
import com.engenhariamaas.inspection.domain.inspection.InspectionRepository;
import com.engenhariamaas.inspection.domain.user.User;
import com.engenhariamaas.inspection.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final InspectionRepository inspectionRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final ConfigurationService configurationService;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 6 * * *")
    @Transactional
    public void generateExpirationNotifications() {

        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        LocalDate today = LocalDate.now();
        LocalDate alertThreshold = today.plusDays(alertDays);

        List<Inspection> inspections =
                inspectionRepository.findActiveForExpirationAlert(alertThreshold);

        if (inspections.isEmpty()) {
            return;
        }

        List<User> recipients = userRepository.findAllByIsActiveTrue();

        for (Inspection inspection : inspections) {
            // Já vencida -> INSPECTION_EXPIRED; ainda dentro da janela -> INSPECTION_NEAR_EXPIRATION.
            // Se a inspeção já teve uma notificação NEAR_EXPIRATION gerada e depois vence, a
            // EXPIRED é criada como um novo registro (histórico preservado, sem duplicar o mesmo tipo).
            NotificationType type = inspection.getExpirationDate().isBefore(today)
                    ? NotificationType.INSPECTION_EXPIRED
                    : NotificationType.INSPECTION_NEAR_EXPIRATION;

            for (User user : recipients) {
                notifyIfNotDuplicated(inspection, type, user);
            }
        }
    }

    private void notifyIfNotDuplicated(Inspection inspection, NotificationType type, User user) {
        boolean alreadyNotified = notificationRepository
                .existsByReferenceIdAndTypeAndUserId(inspection.getId(), type, user.getId());

        if (alreadyNotified) {
            return;
        }

        String customerName = inspection.getCustomer().getLegalName();
        String expirationDate = inspection.getExpirationDate().format(DATE_FORMATTER);

        String title = type == NotificationType.INSPECTION_EXPIRED
                ? "Inspeção vencida"
                : "Inspeção próxima do vencimento";

        String message = type == NotificationType.INSPECTION_EXPIRED
                ? "A inspeção de %s venceu em %s.".formatted(customerName, expirationDate)
                : "A inspeção de %s vence em %s.".formatted(customerName, expirationDate);

        notificationService.create(user.getId(), type, title, message, inspection.getId());
    }
}

package com.engenhariamaas.wartung.domain.notification;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final InspectionRepository inspectionRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final ConfigurationService configurationService;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void generateExpirationNotifications() {

        long startedAt = System.currentTimeMillis();

        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        LocalDate today = LocalDate.now();
        LocalDate alertThreshold = today.plusDays(alertDays);

        List<Inspection> inspections =
                inspectionRepository.findActiveForExpirationAlert(alertThreshold);

        if (inspections.isEmpty()) {
            // DEBUG e não INFO: é o caso mais comum (roda de hora em hora e quase sempre
            // não há nada a alertar). Em INFO, encheria o log com linhas sem informação.
            log.debug("Rotina de notificações: nenhuma inspeção dentro do alerta de {} dias", alertDays);
            return;
        }

        List<User> recipients = userRepository.findAllByIsActiveTrue();
        int created = 0;

        for (Inspection inspection : inspections) {

            NotificationType type = inspection.getExpirationDate().isBefore(today)
                    ? NotificationType.INSPECTION_EXPIRED
                    : NotificationType.INSPECTION_NEAR_EXPIRATION;

            LocalDate alertStart = inspection.getExpirationDate().minusDays(alertDays);

            for (User user : recipients) {

                if (user.getCreatedAt().toLocalDate().isAfter(alertStart)) {
                    continue;
                }

                if (notifyIfNotDuplicated(inspection, type, user)) {
                    created++;
                }
            }
        }

        // Só registra quando houve trabalho de fato, com o resumo do que foi gerado.
        if (created > 0) {
            log.info("Rotina de notificações: {} notificaç{} criada(s) a partir de {} inspeção(ões) "
                            + "e {} usuário(s) ativo(s) em {}ms",
                    created, created == 1 ? "ão" : "ões", inspections.size(), recipients.size(),
                    System.currentTimeMillis() - startedAt);
        } else {
            log.debug("Rotina de notificações: {} inspeção(ões) avaliada(s), nenhuma notificação nova",
                    inspections.size());
        }
    }

    /** @return true se uma notificação foi criada; false se já existia. */
    private boolean notifyIfNotDuplicated(Inspection inspection, NotificationType type, User user) {
        boolean alreadyNotified = notificationRepository
                .existsByReferenceIdAndTypeAndUserId(inspection.getId(), type, user.getId());

        if (alreadyNotified) {
            return false;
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
        return true;
    }
}

package com.engenhariamaas.wartung.domain.notification;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.Reminder;
import com.engenhariamaas.wartung.domain.reminder.ReminderRepository;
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
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /** DES_MENSAGEM é varchar(500) — mesmo limite do texto livre do lembrete (Reminder#text),
     * então corta o texto do usuário para abrir espaço pra data/hora não ultrapassar a coluna. */
    private static final int MESSAGE_MAX_LENGTH = 500;

    private final InspectionRepository inspectionRepository;
    private final ReminderRepository reminderRepository;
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

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void generateReminderNotifications() {

        long startedAt = System.currentTimeMillis();

        int alertDays = configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS);
        LocalDate today = LocalDate.now();
        LocalDate alertThreshold = today.plusDays(alertDays);

        List<Reminder> reminders = reminderRepository.findDueForAlert(alertThreshold);

        if (reminders.isEmpty()) {
            log.debug("Rotina de notificações: nenhum lembrete dentro do alerta de {} dias", alertDays);
            return;
        }

        List<User> recipients = userRepository.findAllByIsActiveTrue();
        int created = 0;

        for (Reminder reminder : reminders) {

            // Janela de alerta deste lembrete especificamente — um lembrete com vencimento
            // distante só passa a valer a pena notificar perto da data dele, mesmo que a
            // consulta já tenha trazido todos os vencidos (ver findDueForAlert).
            LocalDate alertStart = reminder.getDueDate().minusDays(alertDays);

            for (User user : recipients) {

                if (user.getCreatedAt().toLocalDate().isAfter(alertStart)) {
                    continue;
                }

                if (notifyIfNotDuplicated(reminder, user, today)) {
                    created++;
                }
            }
        }

        if (created > 0) {
            log.info("Rotina de notificações: {} notificaç{} de lembrete criada(s) a partir de {} lembrete(s) "
                            + "e {} usuário(s) ativo(s) em {}ms",
                    created, created == 1 ? "ão" : "ões", reminders.size(), recipients.size(),
                    System.currentTimeMillis() - startedAt);
        } else {
            log.debug("Rotina de notificações: {} lembrete(s) avaliado(s), nenhuma notificação nova",
                    reminders.size());
        }
    }

    /** @return true se uma notificação foi criada; false se já existia. */
    private boolean notifyIfNotDuplicated(Reminder reminder, User user, LocalDate today) {
        boolean overdue = reminder.getDueDate().isBefore(today);
        NotificationType type = overdue ? NotificationType.REMINDER_OVERDUE : NotificationType.REMINDER_DUE_SOON;

        boolean alreadyNotified = notificationRepository
                .existsByReferenceIdAndTypeAndUserId(reminder.getId(), type, user.getId());

        if (alreadyNotified) {
            return false;
        }

        String title = overdue ? "Lembrete vencido" : "Lembrete prestes a vencer";
        String message = buildReminderMessage(reminder, overdue);

        notificationService.create(user.getId(), type, title, message, reminder.getId());
        return true;
    }

    /** Mensagem em até 3 linhas — texto do lembrete, empresa (+ serviço da inspeção
     * vinculada, se houver) e a data/hora de vencimento — pra caber na prévia do menu
     * sem virar um bloco só de texto corrido, com o nome da empresa espremido no
     * título. O texto do lembrete é cortado se precisar, pra nunca estourar os 500
     * caracteres da coluna (ver MESSAGE_MAX_LENGTH). */
    private static String buildReminderMessage(Reminder reminder, boolean overdue) {
        String dueLine = (overdue ? "Venceu em " : "Vence em ") + reminder.getDueDate().format(DATE_FORMATTER);
        if (reminder.getDueTime() != null) {
            dueLine += " às " + reminder.getDueTime().format(TIME_FORMATTER);
        }

        String companyLine = linkedCompanyLineOf(reminder);
        String tail = (companyLine != null ? "\n" + companyLine : "") + "\n" + dueLine;

        String text = reminder.getText();
        int maxTextLength = MESSAGE_MAX_LENGTH - tail.length();
        if (text.length() > maxTextLength) {
            text = text.substring(0, Math.max(0, maxTextLength - 1)) + "…";
        }

        return text + tail;
    }

    /** "Empresa" ou "Empresa · Serviço" quando o lembrete está vinculado a uma inspeção —
     * é o único jeito de saber, só pela notificação, a qual inspeção ela se refere, sem
     * repetir toda a ficha da inspeção (capacidade, fabricante etc. ficam de fora de
     * propósito). `null` quando o lembrete é avulso (sem empresa nem inspeção). */
    private static String linkedCompanyLineOf(Reminder reminder) {
        Customer customer = reminder.getCustomer() != null
                ? reminder.getCustomer()
                : reminder.getInspection() != null ? reminder.getInspection().getCustomer() : null;
        if (customer == null) return null;

        String serviceTypeName = reminder.getInspection() != null
                ? reminder.getInspection().getServiceType().getName()
                : null;

        return serviceTypeName != null ? customer.getLegalName() + " · " + serviceTypeName : customer.getLegalName();
    }

    /** @return true se uma notificação foi criada; false se já existia. */
    private boolean notifyIfNotDuplicated(Inspection inspection, NotificationType type, User user) {
        boolean alreadyNotified = notificationRepository
                .existsByReferenceIdAndTypeAndUserId(inspection.getId(), type, user.getId());

        if (alreadyNotified) {
            return false;
        }

        boolean overdue = type == NotificationType.INSPECTION_EXPIRED;

        String title = overdue ? "Inspeção vencida" : "Inspeção próxima do vencimento";

        // Mesma estrutura do lembrete (ver buildReminderMessage) — "Empresa · Serviço" e
        // "Vence em/Venceu em data" em linhas próprias, pra padronizar as duas notificações
        // e não truncar a data no meio de uma frase corrida quando o nome da empresa é longo.
        String message = "%s · %s\n%s %s".formatted(
                inspection.getCustomer().getLegalName(),
                inspection.getServiceType().getName(),
                overdue ? "Venceu em" : "Vence em",
                inspection.getExpirationDate().format(DATE_FORMATTER));

        notificationService.create(user.getId(), type, title, message, inspection.getId());
        return true;
    }
}

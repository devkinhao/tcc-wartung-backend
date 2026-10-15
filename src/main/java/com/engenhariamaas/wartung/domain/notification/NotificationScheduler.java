package com.engenhariamaas.wartung.domain.notification;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionFollowUpStatus;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.Reminder;
import com.engenhariamaas.wartung.domain.reminder.ReminderKind;
import com.engenhariamaas.wartung.domain.reminder.ReminderRepository;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /** DES_MENSAGEM é varchar(500), mesmo limite do texto do lembrete. */
    private static final int MESSAGE_MAX_LENGTH = 500;

    /** Dias antes do vencimento do aviso final, gerado só quando a janela de alerta é maior que isso. */
    private static final int FINAL_WARNING_DAYS = 7;

    /** Dias após avisar o cliente, sem agendar o serviço, para o acompanhamento ser considerado parado. */
    private static final int FOLLOW_UP_STALLED_DAYS = 7;

    /** Aviso de uma inspeção e o dia em que o evento correspondente ocorre. */
    private record InspectionAlert(NotificationType type, LocalDate eventDate) {}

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
            // DEBUG: caso mais comum (roda de hora em hora), não vale poluir o INFO.
            log.debug("Notification job: no inspections within the {}-day alert window", alertDays);
            return;
        }

        List<User> recipients = userRepository.findAllByIsActiveTrue();
        int created = 0;

        for (Inspection inspection : inspections) {

            for (InspectionAlert alert : alertsOf(inspection, today, alertDays)) {

                for (User user : recipients) {

                    // Quem entrou depois do evento não recebe o aviso retroativo.
                    if (user.getCreatedAt().toLocalDate().isAfter(alert.eventDate())) {
                        continue;
                    }

                    if (notifyIfNotDuplicated(inspection, alert.type(), user)) {
                        created++;
                    }
                }
            }
        }

        if (created > 0) {
            log.info("Notification job: {} notification(s) created from {} inspection(s) "
                            + "and {} active user(s) in {}ms",
                    created, inspections.size(), recipients.size(),
                    System.currentTimeMillis() - startedAt);
        } else {
            log.debug("Notification job: {} inspection(s) evaluated, no new notifications",
                    inspections.size());
        }
    }

    /** Roda a cada minuto para avisar que o lembrete venceu no horário marcado; sem horário, vence no fim do dia. */
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void generateReminderNotifications() {

        long startedAt = System.currentTimeMillis();

        int alertDays = configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS);
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalDate alertThreshold = today.plusDays(alertDays);

        List<Reminder> reminders = reminderRepository.findDueForAlert(alertThreshold);

        if (reminders.isEmpty()) {
            log.debug("Notification job: no reminders within the {}-day alert window", alertDays);
            return;
        }

        List<User> recipients = userRepository.findAllByIsActiveTrue();
        int created = 0;

        for (Reminder reminder : reminders) {

            for (User user : recipients) {

                // Quem entrou depois da criação do lembrete não recebe o aviso retroativo.
                if (user.getCreatedAt().isAfter(reminder.getCreatedAt())) {
                    continue;
                }

                if (notifyIfNotDuplicated(reminder, user, now)) {
                    created++;
                }
            }
        }

        if (created > 0) {
            log.info("Notification job: {} reminder notification(s) created from {} reminder(s) "
                            + "and {} active user(s) in {}ms",
                    created, reminders.size(), recipients.size(),
                    System.currentTimeMillis() - startedAt);
        } else {
            log.debug("Notification job: {} reminder(s) evaluated, no new notifications",
                    reminders.size());
        }
    }

    /** @return true se uma notificação foi criada; false se já existia. */
    private boolean notifyIfNotDuplicated(Reminder reminder, User user, LocalDateTime now) {
        boolean overdue = isOverdue(reminder, now);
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

    /** Vencido no horário marcado, ou no dia seguinte quando não há horário. */
    private static boolean isOverdue(Reminder reminder, LocalDateTime now) {
        if (reminder.getDueDate().isBefore(now.toLocalDate())) {
            return true;
        }
        return reminder.getDueDate().isEqual(now.toLocalDate())
                && reminder.getDueTime() != null
                && !reminder.getDueTime().isAfter(now.toLocalTime());
    }

    /** Até 3 linhas (texto, empresa/serviço, vencimento) para caber na prévia do menu; o texto é cortado para respeitar a coluna. */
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

    /** "Empresa" ou "Empresa · Serviço"; {@code null} quando o lembrete é avulso. */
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

    /**
     * Avisos que a inspeção merece hoje, cada um com o dia do seu evento: o início da janela de alerta,
     * o aviso final, o vencimento e o dia em que o acompanhamento passou a ser considerado parado,
     * que não vale quando já existe um lembrete futuro para retomar o contato com o cliente.
     */
    private List<InspectionAlert> alertsOf(Inspection inspection, LocalDate today, int alertDays) {
        LocalDate expirationDate = inspection.getExpirationDate();
        List<InspectionAlert> alerts = new ArrayList<>();

        if (expirationDate.isBefore(today)) {
            alerts.add(new InspectionAlert(NotificationType.INSPECTION_EXPIRED, expirationDate));
        } else {
            alerts.add(new InspectionAlert(
                    NotificationType.INSPECTION_NEAR_EXPIRATION, expirationDate.minusDays(alertDays)));

            if (FINAL_WARNING_DAYS < alertDays && !expirationDate.isAfter(today.plusDays(FINAL_WARNING_DAYS))) {
                alerts.add(new InspectionAlert(
                        NotificationType.INSPECTION_FINAL_WARNING, expirationDate.minusDays(FINAL_WARNING_DAYS)));
            }
        }

        LocalDate notifiedDate = inspection.getCustomerNotifiedDate();
        if (inspection.getFollowUpStatus() == InspectionFollowUpStatus.CUSTOMER_NOTIFIED && notifiedDate != null) {
            LocalDate stalledDate = notifiedDate.plusDays(FOLLOW_UP_STALLED_DAYS);
            if (!stalledDate.isAfter(today) && !reminderRepository
                    .existsByInspectionIdAndKindAndDoneFalseAndDueDateGreaterThanEqual(
                            inspection.getId(), ReminderKind.CONTACT, today)) {
                alerts.add(new InspectionAlert(NotificationType.INSPECTION_FOLLOW_UP_STALLED, stalledDate));
            }
        }

        return alerts;
    }

    /** @return true se uma notificação foi criada; false se já existia. */
    private boolean notifyIfNotDuplicated(Inspection inspection, NotificationType type, User user) {
        // O acompanhamento parado pode se repetir se o cliente for avisado de novo; vale o aviso feito após o último contato.
        boolean alreadyNotified = type == NotificationType.INSPECTION_FOLLOW_UP_STALLED
                ? notificationRepository.existsByReferenceIdAndTypeAndUserIdAndCreatedAtAfter(
                        inspection.getId(), type, user.getId(), inspection.getCustomerNotifiedDate().atStartOfDay())
                : notificationRepository.existsByReferenceIdAndTypeAndUserId(inspection.getId(), type, user.getId());

        if (alreadyNotified) {
            return false;
        }

        String company = "%s · %s".formatted(
                inspection.getCustomer().getLegalName(), inspection.getServiceType().getName());
        String expiration = inspection.getExpirationDate().format(DATE_FORMATTER);

        String title = switch (type) {
            case INSPECTION_EXPIRED -> "Inspeção vencida";
            case INSPECTION_FINAL_WARNING -> "Inspeção vence em até %d dias".formatted(FINAL_WARNING_DAYS);
            case INSPECTION_FOLLOW_UP_STALLED -> "Acompanhamento parado";
            default -> "Inspeção próxima do vencimento";
        };

        String message = switch (type) {
            case INSPECTION_EXPIRED -> "%s\nVenceu em %s".formatted(company, expiration);
            case INSPECTION_FOLLOW_UP_STALLED -> "%s\nCliente avisado em %s, sem agendamento".formatted(
                    company, inspection.getCustomerNotifiedDate().format(DATE_FORMATTER));
            default -> "%s\nVence em %s".formatted(company, expiration);
        };

        notificationService.create(user.getId(), type, title, message, inspection.getId());
        return true;
    }
}

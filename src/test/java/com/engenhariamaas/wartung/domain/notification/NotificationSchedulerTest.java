package com.engenhariamaas.wartung.domain.notification;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionFollowUpStatus;
import com.engenhariamaas.wartung.domain.reminder.Reminder;
import com.engenhariamaas.wartung.domain.reminder.ReminderKind;
import com.engenhariamaas.wartung.domain.reminder.ReminderRepository;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationSchedulerTest {

    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private ReminderRepository reminderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private ConfigurationService configurationService;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationScheduler notificationScheduler;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static User activeUser(Long id, LocalDate createdAt) {
        User user = new User();
        user.setId(id);
        user.setCreatedAt(createdAt.atStartOfDay());
        return user;
    }

    private static Reminder reminderDue(LocalDate dueDate) {
        Reminder reminder = new Reminder();
        reminder.setId(1L);
        reminder.setText("Ligar para o cliente");
        reminder.setDueDate(dueDate);
        reminder.setDone(false);
        reminder.setCreatedAt(LocalDateTime.now().minusDays(1));
        return reminder;
    }

    @Test
    void generateReminderNotificationsShouldDoNothingWhenNoReminderIsDue() {
        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of());

        notificationScheduler.generateReminderNotifications();

        verify(userRepository, never()).findAllByIsActiveTrue();
        verify(notificationService, never()).create(anyLong(), any(), any(), any(), anyLong());
    }

    @Test
    void generateReminderNotificationsShouldUseGenericTitleAndTwoLineMessageWhenStandalone() {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(1);
        Reminder reminder = reminderDue(dueDate);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(dueDate)).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(1L, NotificationType.REMINDER_DUE_SOON, 10L))
                .thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        // Sem empresa: só 2 linhas (texto e vencimento). O título nunca leva nome de empresa.
        String expectedDate = dueDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), eq(NotificationType.REMINDER_DUE_SOON), eq("Lembrete prestes a vencer"),
                eq("Ligar para o cliente\nVence em " + expectedDate), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldUseThreeLineMessageWhenLinkedToCustomer() {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(1);
        Reminder reminder = reminderDue(dueDate);
        Customer customer = new Customer();
        customer.setLegalName("Acme Ltda");
        reminder.setCustomer(customer);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        String expectedDate = dueDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), any(), eq("Lembrete prestes a vencer"),
                eq("Ligar para o cliente\nAcme Ltda\nVence em " + expectedDate), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldAppendServiceTypeToCompanyLineWhenLinkedToInspection() {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(1);
        Reminder reminder = reminderDue(dueDate);
        Customer customer = new Customer();
        customer.setLegalName("Beta S.A.");
        Inspection inspection = new Inspection();
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Caldeira", null));
        reminder.setInspection(inspection);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        // "Empresa · Serviço" é o que identifica a inspeção a que o lembrete se refere.
        String expectedDate = dueDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), any(), any(),
                eq("Ligar para o cliente\nBeta S.A. · Caldeira\nVence em " + expectedDate), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldAppendServiceTypeWhenCustomerAndInspectionAreBothSet() {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(1);
        Reminder reminder = reminderDue(dueDate);
        Customer customer = new Customer();
        customer.setLegalName("Gama Ltda");
        reminder.setCustomer(customer);
        Inspection inspection = new Inspection();
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Compressor", null));
        reminder.setInspection(inspection);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        String expectedDate = dueDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), any(), any(),
                eq("Ligar para o cliente\nGama Ltda · Compressor\nVence em " + expectedDate), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldAppendDueTimeToDueLineWhenReminderHasOne() {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(1);
        Reminder reminder = reminderDue(dueDate);
        reminder.setDueTime(LocalTime.of(14, 30));

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        String expectedDate = dueDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), any(), any(),
                eq("Ligar para o cliente\nVence em " + expectedDate + " às 14:30"), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldUseOverdueTypeTitleAndWordingWhenDueDateHasPassed() {
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.minusDays(3);
        Reminder reminder = reminderDue(dueDate);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        // Tipo próprio (REMINDER_OVERDUE): o frontend colore a bolinha de vermelho e permite renotificar na transição.
        String expectedDate = dueDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), eq(NotificationType.REMINDER_OVERDUE), eq("Lembrete vencido"),
                eq("Ligar para o cliente\nVenceu em " + expectedDate), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldNotifyOverdueAtTheDueTimeWhenReminderIsDueTodayAndTimeHasPassed() {
        LocalDate today = LocalDate.now();
        Reminder reminder = reminderDue(today);
        reminder.setDueTime(LocalTime.MIN);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        // O horário passou no próprio dia: já é vencido, sem esperar o dia seguinte.
        verify(notificationService).create(
                eq(10L), eq(NotificationType.REMINDER_OVERDUE), eq("Lembrete vencido"),
                eq("Ligar para o cliente\nVenceu em " + today.format(DATE_FORMATTER) + " às 00:00"), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldKeepDueSoonWhenReminderIsDueTodayButTimeHasNotArrived() {
        LocalDate today = LocalDate.now();
        Reminder reminder = reminderDue(today);
        reminder.setDueTime(LocalTime.MAX);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        verify(notificationService).create(
                eq(10L), eq(NotificationType.REMINDER_DUE_SOON), eq("Lembrete prestes a vencer"), any(), eq(1L));
    }

    @Test
    void generateReminderNotificationsShouldTruncateLongTextSoMessageNeverExceedsColumnLimit() {
        LocalDate today = LocalDate.now();
        Reminder reminder = reminderDue(today.plusDays(1));
        reminder.setText("x".repeat(500));

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificationService).create(eq(10L), any(), any(), messageCaptor.capture(), eq(1L));
        String message = messageCaptor.getValue();
        assertThat(message).hasSizeLessThanOrEqualTo(500);
        assertThat(message).endsWith("…\nVence em " + today.plusDays(1).format(DATE_FORMATTER));
    }

    @Test
    void generateReminderNotificationsShouldNotifyAgainWhenReminderTransitionsToOverdue() {
        LocalDate today = LocalDate.now();
        Reminder reminder = reminderDue(today.minusDays(1));

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        // O dedupe é por tipo: REMINDER_DUE_SOON e REMINDER_OVERDUE são chaves independentes.
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(1L, NotificationType.REMINDER_OVERDUE, 10L))
                .thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        verify(notificationService).create(eq(10L), eq(NotificationType.REMINDER_OVERDUE), any(), any(), eq(1L));
        verify(notificationRepository, never())
                .existsByReferenceIdAndTypeAndUserId(1L, NotificationType.REMINDER_DUE_SOON, 10L);
    }

    @Test
    void generateReminderNotificationsShouldSkipUserAlreadyNotifiedForThatReminder() {
        LocalDate today = LocalDate.now();
        Reminder reminder = reminderDue(today);

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(1L, NotificationType.REMINDER_DUE_SOON, 10L))
                .thenReturn(true);

        notificationScheduler.generateReminderNotifications();

        verify(notificationService, never()).create(anyLong(), any(), any(), any(), anyLong());
    }

    @Test
    void generateReminderNotificationsShouldSkipUserCreatedAfterTheReminder() {
        LocalDate today = LocalDate.now();
        // Usuário criado depois do lembrete não deve receber o aviso retroativo.
        Reminder reminder = reminderDue(today.plusDays(1));

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.plusDays(1))));

        notificationScheduler.generateReminderNotifications();

        verify(notificationRepository, never()).existsByReferenceIdAndTypeAndUserId(any(), any(), any());
        verify(notificationService, never()).create(anyLong(), any(), any(), any(), anyLong());
    }

    @Test
    void generateReminderNotificationsShouldNotifyEveryActiveUserRegardlessOfOwnership() {
        LocalDate today = LocalDate.now();
        Reminder reminder = reminderDue(today.plusDays(1));

        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(reminderRepository.findDueForAlert(any())).thenReturn(List.of(reminder));
        when(userRepository.findAllByIsActiveTrue()).thenReturn(List.of(
                activeUser(10L, today.minusYears(1)),
                activeUser(20L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateReminderNotifications();

        verify(notificationService).create(eq(10L), any(), any(), any(), eq(1L));
        verify(notificationService).create(eq(20L), any(), any(), any(), eq(1L));
    }

    @Test
    void generateExpirationNotificationsShouldUseCompanyServiceAndDueLineWhenNearExpiration() {
        LocalDate today = LocalDate.now();
        LocalDate expirationDate = today.plusDays(10);

        Customer customer = new Customer();
        customer.setLegalName("Delta Têxtil LTDA");

        Inspection inspection = new Inspection();
        inspection.setId(5L);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Caldeira", null));
        inspection.setExpirationDate(expirationDate);

        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(30);
        when(inspectionRepository.findActiveForExpirationAlert(any())).thenReturn(List.of(inspection));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateExpirationNotifications();

        // Mesma estrutura de buildReminderMessage.
        String expectedDate = expirationDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), eq(NotificationType.INSPECTION_NEAR_EXPIRATION), eq("Inspeção próxima do vencimento"),
                eq("Delta Têxtil LTDA · Caldeira\nVence em " + expectedDate), eq(5L));
    }

    @Test
    void generateExpirationNotificationsShouldUseOverdueWordingWhenExpired() {
        LocalDate today = LocalDate.now();
        LocalDate expirationDate = today.minusDays(5);

        Customer customer = new Customer();
        customer.setLegalName("Delta Têxtil LTDA");

        Inspection inspection = new Inspection();
        inspection.setId(5L);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Caldeira", null));
        inspection.setExpirationDate(expirationDate);

        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(30);
        when(inspectionRepository.findActiveForExpirationAlert(any())).thenReturn(List.of(inspection));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateExpirationNotifications();

        String expectedDate = expirationDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), eq(NotificationType.INSPECTION_EXPIRED), eq("Inspeção vencida"),
                eq("Delta Têxtil LTDA · Caldeira\nVenceu em " + expectedDate), eq(5L));
    }

    private static Inspection inspectionExpiringOn(LocalDate expirationDate) {
        Customer customer = new Customer();
        customer.setLegalName("Delta Têxtil LTDA");

        Inspection inspection = new Inspection();
        inspection.setId(5L);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Caldeira", null));
        inspection.setExpirationDate(expirationDate);
        return inspection;
    }

    @Test
    void generateExpirationNotificationsShouldSkipUserCreatedAfterTheNearExpirationAlertStarted() {
        LocalDate today = LocalDate.now();
        // O alerta começou há 5 dias (vencimento em 25, janela de 30): o evento é anterior ao usuário.
        Inspection inspection = inspectionExpiringOn(today.plusDays(25));

        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(30);
        when(inspectionRepository.findActiveForExpirationAlert(any())).thenReturn(List.of(inspection));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusDays(1))));

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService, never()).create(anyLong(), any(), any(), any(), anyLong());
    }

    @Test
    void generateExpirationNotificationsShouldNotifyExpiredToUserCreatedAfterAlertStartButBeforeExpiration() {
        LocalDate today = LocalDate.now();
        // Venceu há 5 dias; o alerta começou há 35. O usuário entrou entre os dois: o vencimento ocorreu com ele no sistema.
        Inspection inspection = inspectionExpiringOn(today.minusDays(5));

        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(30);
        when(inspectionRepository.findActiveForExpirationAlert(any())).thenReturn(List.of(inspection));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusDays(10))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService).create(
                eq(10L), eq(NotificationType.INSPECTION_EXPIRED), any(), any(), eq(5L));
    }

    @Test
    void generateExpirationNotificationsShouldSkipExpiredForUserCreatedAfterTheExpiration() {
        LocalDate today = LocalDate.now();
        Inspection inspection = inspectionExpiringOn(today.minusDays(5));

        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(30);
        when(inspectionRepository.findActiveForExpirationAlert(any())).thenReturn(List.of(inspection));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, today.minusDays(1))));

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService, never()).create(anyLong(), any(), any(), any(), anyLong());
    }

    private void givenOneInspectionAndOneOldUser(Inspection inspection, int alertDays) {
        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(alertDays);
        when(inspectionRepository.findActiveForExpirationAlert(any())).thenReturn(List.of(inspection));
        when(userRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(activeUser(10L, LocalDate.now().minusYears(1))));
        when(notificationRepository.existsByReferenceIdAndTypeAndUserId(any(), any(), any())).thenReturn(false);
        // Só os testes de acompanhamento parado chegam a consultar este.
        lenient().when(notificationRepository.existsByReferenceIdAndTypeAndUserIdAndCreatedAtAfter(
                any(), any(), any(), any())).thenReturn(false);
    }

    @Test
    void generateExpirationNotificationsShouldAlsoSendTheFinalWarningWhenExpirationIsWithinSevenDays() {
        LocalDate expirationDate = LocalDate.now().plusDays(5);
        givenOneInspectionAndOneOldUser(inspectionExpiringOn(expirationDate), 30);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService).create(
                eq(10L), eq(NotificationType.INSPECTION_NEAR_EXPIRATION), any(), any(), eq(5L));
        verify(notificationService).create(
                eq(10L), eq(NotificationType.INSPECTION_FINAL_WARNING), eq("Inspeção vence em até 7 dias"),
                eq("Delta Têxtil LTDA · Caldeira\nVence em " + expirationDate.format(DATE_FORMATTER)), eq(5L));
    }

    @Test
    void generateExpirationNotificationsShouldNotSendTheFinalWarningWhileExpirationIsFartherThanSevenDays() {
        givenOneInspectionAndOneOldUser(inspectionExpiringOn(LocalDate.now().plusDays(10)), 30);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService, never()).create(
                anyLong(), eq(NotificationType.INSPECTION_FINAL_WARNING), any(), any(), anyLong());
    }

    @Test
    void generateExpirationNotificationsShouldNotSendTheFinalWarningWhenTheAlertWindowIsNotLargerThanIt() {
        givenOneInspectionAndOneOldUser(inspectionExpiringOn(LocalDate.now().plusDays(3)), 7);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService).create(
                eq(10L), eq(NotificationType.INSPECTION_NEAR_EXPIRATION), any(), any(), eq(5L));
        verify(notificationService, never()).create(
                anyLong(), eq(NotificationType.INSPECTION_FINAL_WARNING), any(), any(), anyLong());
    }

    private static Inspection notifiedInspection(LocalDate notifiedDate, InspectionFollowUpStatus status) {
        Inspection inspection = inspectionExpiringOn(LocalDate.now().plusDays(20));
        inspection.setFollowUpStatus(status);
        inspection.setCustomerNotifiedDate(notifiedDate);
        return inspection;
    }

    @Test
    void generateExpirationNotificationsShouldWarnWhenTheCustomerWasNotifiedAWeekAgoWithoutScheduling() {
        LocalDate notifiedDate = LocalDate.now().minusDays(8);
        givenOneInspectionAndOneOldUser(
                notifiedInspection(notifiedDate, InspectionFollowUpStatus.CUSTOMER_NOTIFIED), 30);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService).create(
                eq(10L), eq(NotificationType.INSPECTION_FOLLOW_UP_STALLED), eq("Acompanhamento parado"),
                eq("Delta Têxtil LTDA · Caldeira\nCliente avisado em "
                        + notifiedDate.format(DATE_FORMATTER) + ", sem agendamento"), eq(5L));
    }

    @Test
    void generateExpirationNotificationsShouldNotWarnBeforeAWeekPassesSinceTheCustomerWasNotified() {
        givenOneInspectionAndOneOldUser(
                notifiedInspection(LocalDate.now().minusDays(3), InspectionFollowUpStatus.CUSTOMER_NOTIFIED), 30);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService, never()).create(
                anyLong(), eq(NotificationType.INSPECTION_FOLLOW_UP_STALLED), any(), any(), anyLong());
    }

    @Test
    void generateExpirationNotificationsShouldNotWarnWhenTheServiceIsAlreadyScheduled() {
        givenOneInspectionAndOneOldUser(
                notifiedInspection(LocalDate.now().minusDays(10), InspectionFollowUpStatus.SERVICE_SCHEDULED), 30);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService, never()).create(
                anyLong(), eq(NotificationType.INSPECTION_FOLLOW_UP_STALLED), any(), any(), anyLong());
    }

    @Test
    void generateExpirationNotificationsShouldNotWarnWhenAReminderToContactTheCustomerIsPending() {
        givenOneInspectionAndOneOldUser(
                notifiedInspection(LocalDate.now().minusDays(8), InspectionFollowUpStatus.CUSTOMER_NOTIFIED), 30);
        when(reminderRepository.existsByInspectionIdAndKindAndDoneFalseAndDueDateGreaterThanEqual(
                eq(5L), eq(ReminderKind.CONTACT), any()))
                .thenReturn(true);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService, never()).create(
                anyLong(), eq(NotificationType.INSPECTION_FOLLOW_UP_STALLED), any(), any(), anyLong());
    }

    @Test
    void generateExpirationNotificationsShouldNotRepeatTheStalledWarningSinceTheLastContact() {
        givenOneInspectionAndOneOldUser(
                notifiedInspection(LocalDate.now().minusDays(8), InspectionFollowUpStatus.CUSTOMER_NOTIFIED), 30);
        when(notificationRepository.existsByReferenceIdAndTypeAndUserIdAndCreatedAtAfter(
                eq(5L), eq(NotificationType.INSPECTION_FOLLOW_UP_STALLED), eq(10L), any())).thenReturn(true);

        notificationScheduler.generateExpirationNotifications();

        verify(notificationService, never()).create(
                anyLong(), eq(NotificationType.INSPECTION_FOLLOW_UP_STALLED), any(), any(), anyLong());
    }
}

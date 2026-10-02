package com.engenhariamaas.wartung.domain.notification;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.Reminder;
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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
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

        // Sem empresa vinculada: só 2 linhas (texto do lembrete + vencimento), sem a
        // linha do meio. Título nunca leva nome de empresa — só "vencido"/"prestes a
        // vencer", curto o bastante pra não truncar na prévia do menu.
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

        // "Empresa · Serviço" é o único jeito de saber, só pela notificação, a qual
        // inspeção o lembrete se refere — sem isso o nome da empresa sozinho não diz
        // nada sobre qual das inspeções dela está em jogo.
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

        // Tipo próprio (REMINDER_OVERDUE, não REMINDER_DUE_SOON) — é o que permite ao
        // frontend colorir a bolinha de vermelho e, de quebra, permite notificar de novo
        // se o lembrete passar de "prestes a vencer" para "vencido" sem ser concluído
        // (ver teste generateReminderNotificationsShouldNotifyAgainWhenReminderTransitionsToOverdue).
        String expectedDate = dueDate.format(DATE_FORMATTER);
        verify(notificationService).create(
                eq(10L), eq(NotificationType.REMINDER_OVERDUE), eq("Lembrete vencido"),
                eq("Ligar para o cliente\nVenceu em " + expectedDate), eq(1L));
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
        // O dedupe olha só o tipo da vez (REMINDER_OVERDUE, já que o lembrete está vencido)
        // — nunca consulta se REMINDER_DUE_SOON já existia. É exatamente isso que permite
        // notificar de novo quando um lembrete passa de "prestes a vencer" para "vencido":
        // são chaves de dedupe independentes, uma por tipo.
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
    void generateReminderNotificationsShouldSkipUserCreatedAfterReminderAlertWindowStarted() {
        LocalDate today = LocalDate.now();
        // Alerta de 1 dia, lembrete vence em 1 dia -> janela começa hoje. Usuário criado
        // amanhã (depois da janela começar) não deve ser inundado com o aviso.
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

        // Mesma estrutura do lembrete: "Empresa · Serviço" numa linha, "Vence em/Venceu
        // em data" na outra — padronizado pra não truncar a data no meio de uma frase
        // corrida quando o nome da empresa é longo (ver buildReminderMessage).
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
}

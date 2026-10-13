package com.engenhariamaas.wartung.domain.user;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.Reminder;
import com.engenhariamaas.wartung.domain.reminder.ReminderRepository;
import com.engenhariamaas.wartung.domain.user.preference.UserPreference;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceRepository;
import com.engenhariamaas.wartung.infra.mail.MailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InactivityNoticeSchedulerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserPreferenceRepository userPreferenceRepository;
    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private ReminderRepository reminderRepository;
    @Mock
    private ConfigurationService configurationService;
    @Mock
    private MailService mailService;

    @InjectMocks
    private InactivityNoticeScheduler scheduler;

    private static User inactiveUser(Long id, String email, int daysAway) {
        User user = new User();
        user.setId(id);
        user.setFullName("Maria");
        user.setEmail(email);
        user.setCreatedAt(LocalDateTime.now().minusYears(1));
        user.setLastAccessAt(LocalDateTime.now().minusDays(daysAway));
        return user;
    }

    private static Inspection inspectionExpiringOn(LocalDate expirationDate) {
        Inspection inspection = new Inspection();
        inspection.setExpirationDate(expirationDate);
        return inspection;
    }

    private void givenMailConfiguredAndPending(List<Inspection> inspections, int reminders) {
        when(configurationService.getValue(ConfigNames.MAIL_HOST)).thenReturn("smtp.example.com");
        when(configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS)).thenReturn(30);
        when(configurationService.getIntValue(ConfigNames.REMINDER_ALERT_DAYS)).thenReturn(1);
        when(inspectionRepository.findActiveForExpirationAlert(any())).thenReturn(inspections);
        when(reminderRepository.findDueForAlert(any())).thenReturn(java.util.Collections.nCopies(reminders, new Reminder()));
    }

    @Test
    void notifyInactiveUsersShouldDoNothingWhenEmailIsNotConfigured() {
        when(configurationService.getValue(ConfigNames.MAIL_HOST)).thenReturn("");

        scheduler.notifyInactiveUsers();

        verify(userRepository, never()).findInactiveNotYetNotified(any());
        verify(mailService, never()).send(anyString(), anyString(), anyString(), anyBoolean());
    }

    @Test
    void notifyInactiveUsersShouldSendSummaryWithoutCopyAndMarkTheNotice() {
        LocalDate today = LocalDate.now();
        User user = inactiveUser(1L, "maria@example.com", 9);
        when(userRepository.findInactiveNotYetNotified(any())).thenReturn(List.of(user));
        when(userPreferenceRepository.findByUserIdAndName(eq(1L), any())).thenReturn(Optional.empty());
        givenMailConfiguredAndPending(List.of(
                inspectionExpiringOn(today.minusDays(3)),
                inspectionExpiringOn(today.minusDays(1)),
                inspectionExpiringOn(today.plusDays(10))), 4);

        scheduler.notifyInactiveUsers();

        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(mailService).send(eq("maria@example.com"), eq("Você tem pendências - Wartung"), body.capture(), eq(false));
        assertThat(body.getValue())
                .contains("Faz 9 dias")
                .contains("- 2 inspeção(ões) vencida(s)")
                .contains("- 1 inspeção(ões) vencendo nos próximos 30 dias")
                .contains("- 4 lembrete(s) pendente(s)");
        assertThat(user.getInactivityNoticeAt()).isNotNull();
    }

    @Test
    void notifyInactiveUsersShouldWriteInEnglishWhenThePreferenceSaysSo() {
        User user = inactiveUser(1L, "maria@example.com", 8);
        UserPreference preference = new UserPreference();
        preference.setValue("en_US");
        when(userRepository.findInactiveNotYetNotified(any())).thenReturn(List.of(user));
        when(userPreferenceRepository.findByUserIdAndName(eq(1L), any())).thenReturn(Optional.of(preference));
        givenMailConfiguredAndPending(List.of(), 1);

        scheduler.notifyInactiveUsers();

        verify(mailService).send(eq("maria@example.com"), eq("You have pending items - Wartung"), any(), eq(false));
    }

    @Test
    void notifyInactiveUsersShouldKeepGoingAndNotMarkTheUserWhoseEmailFailed() {
        User failing = inactiveUser(1L, "falha@example.com", 9);
        User working = inactiveUser(2L, "ok@example.com", 9);
        when(userRepository.findInactiveNotYetNotified(any())).thenReturn(List.of(failing, working));
        when(userPreferenceRepository.findByUserIdAndName(any(), any())).thenReturn(Optional.empty());
        givenMailConfiguredAndPending(List.of(), 1);
        doThrow(new IllegalStateException("smtp down"))
                .when(mailService).send(eq("falha@example.com"), anyString(), anyString(), anyBoolean());

        scheduler.notifyInactiveUsers();

        verify(mailService).send(eq("ok@example.com"), anyString(), anyString(), eq(false));
        assertThat(failing.getInactivityNoticeAt()).isNull();
        assertThat(working.getInactivityNoticeAt()).isNotNull();
    }

    @Test
    void notifyInactiveUsersShouldNotQueryPendingItemsWhenNobodyIsInactive() {
        when(configurationService.getValue(ConfigNames.MAIL_HOST)).thenReturn("smtp.example.com");
        when(userRepository.findInactiveNotYetNotified(any())).thenReturn(List.of());

        scheduler.notifyInactiveUsers();

        verify(inspectionRepository, never()).findActiveForExpirationAlert(any());
        verify(mailService, never()).send(anyString(), anyString(), anyString(), anyBoolean());
    }

    @Test
    void notifyInactiveUsersShouldNotSendNorMarkTheNoticeWhenNothingIsPending() {
        User user = inactiveUser(1L, "maria@example.com", 9);
        when(userRepository.findInactiveNotYetNotified(any())).thenReturn(List.of(user));
        givenMailConfiguredAndPending(List.of(), 0);

        scheduler.notifyInactiveUsers();

        verify(mailService, never()).send(anyString(), anyString(), anyString(), anyBoolean());
        assertThat(user.getInactivityNoticeAt()).isNull();
    }
}

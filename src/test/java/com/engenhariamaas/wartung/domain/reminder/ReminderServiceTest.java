package com.engenhariamaas.wartung.domain.reminder;

import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderCreateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.response.ReminderResponseDTO;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock
    private ReminderRepository reminderRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReminderService reminderService;

    @Test
    void findShouldRequireExactlyOneFilter() {
        for (Object[] filters : new Object[][]{{null, null, null}, {null, null, false}, {1L, 2L, null}, {1L, null, true}}) {
            assertThatThrownBy(() -> reminderService.find((Long) filters[0], (Long) filters[1], (Boolean) filters[2]))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("code", "REMINDER_FILTER_REQUIRED");
        }
    }

    @Test
    void findShouldDelegateToTheGivenFilter() {
        reminderService.find(7L, null, null);
        reminderService.find(null, 8L, null);
        reminderService.find(null, null, true);

        verify(reminderRepository).findByCustomerIdOrderByDueDateAscDueTimeAscIdAsc(7L);
        verify(reminderRepository).findByInspectionIdOrderByDueDateAscDueTimeAscIdAsc(8L);
        verify(reminderRepository).findDue();
    }

    private static Customer customer(long id, String legalName) {
        Customer c = new Customer();
        c.setId(id);
        c.setLegalName(legalName);
        return c;
    }

    private static Inspection inspection(long id, Customer customer, String serviceName) {
        ServiceType serviceType = new ServiceType();
        serviceType.setName(serviceName);

        Inspection i = new Inspection();
        i.setId(id);
        i.setCustomer(customer);
        i.setServiceType(serviceType);
        return i;
    }

    @Test
    void createShouldSaveStandaloneReminderWithoutCustomerOrInspection() {
        ReminderCreateRequestDTO dto =
                new ReminderCreateRequestDTO("Cobrar pagamento", LocalDate.of(2027, 1, 1), null, null, null, null);

        ReminderResponseDTO result = reminderService.create(dto);

        assertThat(result.text()).isEqualTo("Cobrar pagamento");
        assertThat(result.customerId()).isNull();
        assertThat(result.inspectionId()).isNull();
        assertThat(result.done()).isFalse();
    }

    @Test
    void createShouldKeepTheGivenKindAndDefaultToGeneral() {
        assertThat(reminderService.create(new ReminderCreateRequestDTO(
                "Falar com o cliente", LocalDate.of(2027, 1, 1), null, null, null, ReminderKind.CONTACT)).kind())
                .isEqualTo(ReminderKind.CONTACT);
        assertThat(reminderService.create(new ReminderCreateRequestDTO(
                "Comum", LocalDate.of(2027, 1, 1), null, null, null, null)).kind())
                .isEqualTo(ReminderKind.GENERAL);
    }

    @Test
    void createShouldLinkCustomerWhenCustomerIdGiven() {
        Customer acme = customer(1L, "Acme Ltda");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(acme));

        ReminderResponseDTO result = reminderService.create(new ReminderCreateRequestDTO(
                "Retomar contato", LocalDate.of(2027, 1, 1), LocalTime.of(9, 0), 1L, null, null));

        assertThat(result.customerId()).isEqualTo(1L);
        assertThat(result.customerName()).isEqualTo("Acme Ltda");
        assertThat(result.dueDate()).isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(result.dueTime()).isEqualTo(LocalTime.of(9, 0));
    }

    @Test
    void createShouldDeriveCustomerFromInspectionWhenOnlyInspectionLinked() {
        Customer acme = customer(1L, "Acme Ltda");
        Inspection insp = inspection(10L, acme, "Compressor");
        when(inspectionRepository.findById(10L)).thenReturn(Optional.of(insp));

        ReminderResponseDTO result = reminderService.create(new ReminderCreateRequestDTO(
                "Auditor não passou, refazer ano que vem", LocalDate.of(2027, 1, 1), null, null, 10L, null));

        assertThat(result.inspectionId()).isEqualTo(10L);
        assertThat(result.inspectionServiceName()).isEqualTo("Compressor");
        assertThat(result.customerId()).isEqualTo(1L);
        assertThat(result.customerName()).isEqualTo("Acme Ltda");
    }

    @Test
    void createShouldRejectWhenCustomerAndInspectionDisagree() {
        Customer acme = customer(1L, "Acme Ltda");
        Customer other = customer(2L, "Other Ltda");
        Inspection insp = inspection(10L, acme, "Compressor");

        when(customerRepository.findById(2L)).thenReturn(Optional.of(other));
        when(inspectionRepository.findById(10L)).thenReturn(Optional.of(insp));

        assertThatThrownBy(() -> reminderService.create(
                new ReminderCreateRequestDTO("Texto", LocalDate.of(2027, 1, 1), null, 2L, 10L, null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("does not belong");
    }

    @Test
    void createShouldThrowWhenCustomerNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reminderService.create(
                new ReminderCreateRequestDTO("Texto", LocalDate.of(2027, 1, 1), null, 99L, null, null)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateShouldChangeTextDueDateAndDueTime() {
        Reminder reminder = new Reminder();
        reminder.setId(5L);
        reminder.setText("old");
        when(reminderRepository.findById(5L)).thenReturn(Optional.of(reminder));

        ReminderResponseDTO result = reminderService.update(5L,
                new ReminderUpdateRequestDTO("new text", LocalDate.of(2027, 3, 1), LocalTime.of(14, 30)));

        assertThat(result.text()).isEqualTo("new text");
        assertThat(result.dueDate()).isEqualTo(LocalDate.of(2027, 3, 1));
        assertThat(result.dueTime()).isEqualTo(LocalTime.of(14, 30));
    }

    @Test
    void updateShouldThrowWhenReminderNotFound() {
        when(reminderRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reminderService.update(
                404L, new ReminderUpdateRequestDTO("x", LocalDate.of(2027, 1, 1), null)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void completeShouldSetDoneAndCompletedAt() {
        Reminder reminder = new Reminder();
        reminder.setId(7L);
        reminder.setDone(false);
        when(reminderRepository.findById(7L)).thenReturn(Optional.of(reminder));

        ReminderResponseDTO result = reminderService.complete(7L);

        assertThat(result.done()).isTrue();
        assertThat(result.completedAt()).isNotNull();
    }

    @Test
    void reopenShouldClearDoneAndCompletedAt() {
        Reminder reminder = new Reminder();
        reminder.setId(7L);
        reminder.setDone(true);
        reminder.setCompletedAt(java.time.LocalDateTime.now());
        when(reminderRepository.findById(7L)).thenReturn(Optional.of(reminder));

        ReminderResponseDTO result = reminderService.reopen(7L);

        assertThat(result.done()).isFalse();
        assertThat(result.completedAt()).isNull();
    }

    @Test
    void deleteShouldRemoveReminder() {
        Reminder reminder = new Reminder();
        reminder.setId(8L);
        when(reminderRepository.findById(8L)).thenReturn(Optional.of(reminder));

        reminderService.delete(8L);

        org.mockito.Mockito.verify(reminderRepository).delete(reminder);
    }

    @Test
    void findByCustomerShouldDelegateToRepository() {
        Customer acme = customer(1L, "Acme Ltda");
        Reminder reminder = new Reminder();
        reminder.setId(1L);
        reminder.setCustomer(acme);
        when(reminderRepository.findByCustomerIdOrderByDueDateAscDueTimeAscIdAsc(1L)).thenReturn(List.of(reminder));

        List<ReminderResponseDTO> result = reminderService.findByCustomer(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).customerId()).isEqualTo(1L);
    }

    @Test
    void findByInspectionShouldDelegateToRepository() {
        Customer acme = customer(1L, "Acme Ltda");
        Inspection insp = inspection(10L, acme, "Compressor");
        Reminder reminder = new Reminder();
        reminder.setId(2L);
        reminder.setInspection(insp);
        when(reminderRepository.findByInspectionIdOrderByDueDateAscDueTimeAscIdAsc(10L)).thenReturn(List.of(reminder));

        List<ReminderResponseDTO> result = reminderService.findByInspection(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).inspectionId()).isEqualTo(10L);
    }

    @Test
    void findDueShouldDelegateToRepository() {
        Reminder reminder = new Reminder();
        reminder.setId(3L);
        reminder.setText("dateless standalone note");
        when(reminderRepository.findDue()).thenReturn(List.of(reminder));

        List<ReminderResponseDTO> result = reminderService.findDue();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).text()).isEqualTo("dateless standalone note");
    }
}

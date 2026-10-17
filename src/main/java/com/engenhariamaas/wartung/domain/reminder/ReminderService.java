package com.engenhariamaas.wartung.domain.reminder;

import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderCreateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.response.ReminderResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final CustomerRepository customerRepository;
    private final InspectionRepository inspectionRepository;

    /** Exige exatamente um filtro: a empresa, a inspeção ou os pendentes (due). */
    @Transactional(readOnly = true)
    public List<ReminderResponseDTO> find(Long customerId, Long inspectionId, Boolean due) {

        int provided = (customerId != null ? 1 : 0)
                + (inspectionId != null ? 1 : 0)
                + (Boolean.TRUE.equals(due) ? 1 : 0);

        if (provided != 1) {
            throw new BusinessException(
                    "Specify exactly one of customerId, inspectionId, or due=true", "REMINDER_FILTER_REQUIRED");
        }

        if (Boolean.TRUE.equals(due)) return findDue();
        if (customerId != null) return findByCustomer(customerId);
        return findByInspection(inspectionId);
    }

    @Transactional(readOnly = true)
    public List<ReminderResponseDTO> findByCustomer(Long customerId) {
        return reminderRepository.findByCustomerIdOrderByDueDateAscDueTimeAscIdAsc(customerId).stream()
                .map(ReminderResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReminderResponseDTO> findByInspection(Long inspectionId) {
        return reminderRepository.findByInspectionIdOrderByDueDateAscDueTimeAscIdAsc(inspectionId).stream()
                .map(ReminderResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReminderResponseDTO> findDue() {
        return reminderRepository.findDue().stream()
                .map(ReminderResponseDTO::new)
                .toList();
    }

    /** Lembrete ainda não concluído ligado à inspeção. */
    @Transactional(readOnly = true)
    public boolean hasPendingByInspectionId(Long inspectionId) {
        return reminderRepository.existsByInspectionIdAndDoneFalse(inspectionId);
    }

    /** Todos os lembretes da inspeção, concluídos ou não, que saem junto com ela. */
    @Transactional
    public void deleteByInspectionId(Long inspectionId) {
        reminderRepository.deleteAllByInspection(inspectionId);
    }

    /** O lembrete pendente do serviço agendado da inspeção, que sai quando o agendamento é cancelado. */
    @Transactional
    public void deleteServiceReminderByInspectionId(Long inspectionId) {
        reminderRepository.findFirstByInspectionIdAndKindAndDoneFalseOrderByIdDesc(inspectionId, ReminderKind.SERVICE)
                .ifPresent(reminder -> delete(reminder.getId()));
    }

    /** Lembretes pendentes dos tipos dados que perderam o sentido, como o de contato depois do serviço agendado. */
    @Transactional
    public void deletePendingByInspectionIdAndKinds(Long inspectionId, Collection<ReminderKind> kinds) {
        reminderRepository.deletePendingByInspectionAndKinds(inspectionId, kinds);
    }

    /** O cliente foi contatado, então os lembretes de contato que já chegaram ao dia são dados como cumpridos. */
    @Transactional
    public void completeDueContactByInspectionId(Long inspectionId) {
        reminderRepository
                .findByInspectionIdAndKindAndDoneFalseAndDueDateLessThanEqual(
                        inspectionId, ReminderKind.CONTACT, LocalDate.now())
                .forEach(reminder -> complete(reminder.getId()));
    }

    /** Lembrete ainda não concluído ligado à empresa. */
    @Transactional(readOnly = true)
    public boolean hasPendingByCustomerId(Long customerId) {
        return reminderRepository.existsByCustomerIdAndDoneFalse(customerId);
    }

    /** Todos os lembretes da empresa, concluídos ou não, que saem junto com ela. */
    @Transactional
    public void deleteByCustomerId(Long customerId) {
        reminderRepository.deleteAllByCustomer(customerId);
    }

    /** Inspeção desativada não precisa mais de alarme, então só os lembretes pendentes saem. */
    @Transactional
    public void deletePendingByInspectionId(Long inspectionId) {
        reminderRepository.deletePendingByInspection(inspectionId);
    }

    @Transactional
    public ReminderResponseDTO create(ReminderCreateRequestDTO dto) {
        Customer customer = dto.customerId() != null
                ? customerRepository.findById(dto.customerId())
                        .orElseThrow(() -> new EntityNotFoundException("Customer not found"))
                : null;

        Inspection inspection = dto.inspectionId() != null
                ? inspectionRepository.findById(dto.inspectionId())
                        .orElseThrow(() -> new EntityNotFoundException("Inspection not found"))
                : null;

        if (customer != null && inspection != null
                && !inspection.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessException(
                    "Inspection does not belong to the given customer", "REMINDER_CUSTOMER_MISMATCH");
        }

        Customer linkedCustomer = customer != null ? customer : inspection != null ? inspection.getCustomer() : null;
        if (linkedCustomer != null) {
            linkedCustomer.requireActive();
        }
        if (inspection != null) {
            inspection.requireActive();
        }

        Reminder reminder = new Reminder();
        reminder.setText(dto.text().trim());
        reminder.setDueDate(dto.dueDate());
        reminder.setDueTime(dto.dueTime());
        reminder.setDone(false);
        reminder.setKind(dto.kind() != null ? dto.kind() : ReminderKind.GENERAL);
        reminder.setCustomer(customer);
        reminder.setInspection(inspection);

        reminderRepository.save(reminder);

        log.info("Reminder created: id={}, due {}{}, customer id={}, inspection id={}",
                reminder.getId(), reminder.getDueDate(),
                reminder.getDueTime() != null ? " " + reminder.getDueTime() : "",
                customer != null ? customer.getId() : null, inspection != null ? inspection.getId() : null);
        return new ReminderResponseDTO(reminder);
    }

    @Transactional
    public ReminderResponseDTO update(Long id, ReminderUpdateRequestDTO dto) {
        Reminder reminder = findOrThrow(id);

        Customer linkedCustomer = reminder.getCustomer() != null
                ? reminder.getCustomer()
                : reminder.getInspection() != null ? reminder.getInspection().getCustomer() : null;
        if (linkedCustomer != null) {
            linkedCustomer.requireActive();
        }
        if (reminder.getInspection() != null) {
            reminder.getInspection().requireActive();
        }

        reminder.setText(dto.text().trim());
        reminder.setDueDate(dto.dueDate());
        reminder.setDueTime(dto.dueTime());
        return new ReminderResponseDTO(reminder);
    }

    @Transactional
    public ReminderResponseDTO complete(Long id) {
        Reminder reminder = findOrThrow(id);
        reminder.setDone(true);
        reminder.setCompletedAt(LocalDateTime.now());

        log.info("Reminder id={} completed", id);
        return new ReminderResponseDTO(reminder);
    }

    @Transactional
    public ReminderResponseDTO reopen(Long id) {
        Reminder reminder = findOrThrow(id);
        reminder.setDone(false);
        reminder.setCompletedAt(null);
        return new ReminderResponseDTO(reminder);
    }

    @Transactional
    public void delete(Long id) {
        Reminder reminder = findOrThrow(id);
        reminderRepository.delete(reminder);

        // O lembrete não é recuperável, então a exclusão fica registrada.
        log.info("Reminder DELETED: id={}, due {}, done={}", id, reminder.getDueDate(), reminder.getDone());
    }

    private Reminder findOrThrow(Long id) {
        return reminderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reminder not found"));
    }

}

package com.engenhariamaas.wartung.domain.reminder;

import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderCreateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.response.ReminderResponseDTO;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final CustomerRepository customerRepository;
    private final InspectionRepository inspectionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ReminderResponseDTO> findByCustomer(Long customerId) {
        return reminderRepository.findByCustomerIdOrderByDueDateAscDueTimeAscIdAsc(customerId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReminderResponseDTO> findByInspection(Long inspectionId) {
        return reminderRepository.findByInspectionIdOrderByDueDateAscDueTimeAscIdAsc(inspectionId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReminderResponseDTO> findDue() {
        return reminderRepository.findDue().stream()
                .map(this::toDTO)
                .toList();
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

        Reminder reminder = new Reminder();
        reminder.setText(dto.text().trim());
        reminder.setDueDate(dto.dueDate());
        reminder.setDueTime(dto.dueTime());
        reminder.setDone(false);
        reminder.setCustomer(customer);
        reminder.setInspection(inspection);

        reminderRepository.save(reminder);
        return toDTO(reminder);
    }

    @Transactional
    public ReminderResponseDTO update(Long id, ReminderUpdateRequestDTO dto) {
        Reminder reminder = findOrThrow(id);
        reminder.setText(dto.text().trim());
        reminder.setDueDate(dto.dueDate());
        reminder.setDueTime(dto.dueTime());
        return toDTO(reminder);
    }

    @Transactional
    public ReminderResponseDTO complete(Long id) {
        Reminder reminder = findOrThrow(id);
        reminder.setDone(true);
        reminder.setCompletedAt(LocalDateTime.now());
        return toDTO(reminder);
    }

    @Transactional
    public ReminderResponseDTO reopen(Long id) {
        Reminder reminder = findOrThrow(id);
        reminder.setDone(false);
        reminder.setCompletedAt(null);
        return toDTO(reminder);
    }

    @Transactional
    public void delete(Long id) {
        reminderRepository.delete(findOrThrow(id));
    }

    private Reminder findOrThrow(Long id) {
        return reminderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reminder not found"));
    }

    private ReminderResponseDTO toDTO(Reminder reminder) {
        return new ReminderResponseDTO(reminder, usernameOf(reminder.getCreatedBy()), usernameOf(reminder.getUpdatedBy()));
    }

    private String usernameOf(Long userId) {
        if (userId == null) return null;
        return userRepository.findById(userId).map(User::getUsername).orElse(null);
    }

}

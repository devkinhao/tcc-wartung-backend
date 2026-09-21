package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.reminder.ReminderCleanupScheduler;
import com.engenhariamaas.wartung.domain.reminder.ReminderService;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderCreateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.reminder.dto.response.ReminderResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;
    private final ReminderCleanupScheduler reminderCleanupScheduler;

    @GetMapping
    public List<ReminderResponseDTO> findAll(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long inspectionId,
            @RequestParam(required = false) Boolean due) {

        int provided = (customerId != null ? 1 : 0)
                + (inspectionId != null ? 1 : 0)
                + (Boolean.TRUE.equals(due) ? 1 : 0);

        if (provided != 1) {
            throw new BusinessException(
                    "Specify exactly one of customerId, inspectionId, or due=true", "REMINDER_FILTER_REQUIRED");
        }

        if (Boolean.TRUE.equals(due)) return reminderService.findDue();
        if (customerId != null) return reminderService.findByCustomer(customerId);
        return reminderService.findByInspection(inspectionId);
    }

    @PostMapping
    public ResponseEntity<ReminderResponseDTO> create(@Valid @RequestBody ReminderCreateRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reminderService.create(dto));
    }

    @PatchMapping("/{id}")
    public ReminderResponseDTO update(@PathVariable Long id, @Valid @RequestBody ReminderUpdateRequestDTO dto) {
        return reminderService.update(id, dto);
    }

    @PostMapping("/{id}/complete")
    public ReminderResponseDTO complete(@PathVariable Long id) {
        return reminderService.complete(id);
    }

    @PostMapping("/{id}/reopen")
    public ReminderResponseDTO reopen(@PathVariable Long id) {
        return reminderService.reopen(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reminderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/cleanup")
    public ResponseEntity<Void> triggerCleanupNow() {
        reminderCleanupScheduler.deleteOverdueReminders();
        return ResponseEntity.noContent().build();
    }

}

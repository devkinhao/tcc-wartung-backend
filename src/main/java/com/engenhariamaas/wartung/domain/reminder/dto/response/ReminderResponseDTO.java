package com.engenhariamaas.wartung.domain.reminder.dto.response;

import com.engenhariamaas.wartung.domain.reminder.Reminder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReminderResponseDTO(
        Long id,
        String text,
        LocalDate dueDate,
        LocalTime dueTime,
        boolean done,
        LocalDateTime completedAt,
        Long customerId,
        String customerName,
        Long inspectionId,
        String inspectionServiceName,
        LocalDateTime createdAt,
        String createdByUsername,
        LocalDateTime updatedAt,
        String updatedByUsername
) {
    // Quando só a inspeção está vinculada (sem cliente direto), o cliente é derivado
    // de inspection.getCustomer() — assim a UI sempre sabe a qual empresa um lembrete
    // se relaciona, mesmo vinculado só à inspeção.
    public ReminderResponseDTO(Reminder r, String createdByUsername, String updatedByUsername) {
        this(
                r.getId(),
                r.getText(),
                r.getDueDate(),
                r.getDueTime(),
                Boolean.TRUE.equals(r.getDone()),
                r.getCompletedAt(),
                r.getCustomer() != null ? r.getCustomer().getId()
                        : r.getInspection() != null ? r.getInspection().getCustomer().getId() : null,
                r.getCustomer() != null ? r.getCustomer().getLegalName()
                        : r.getInspection() != null ? r.getInspection().getCustomer().getLegalName() : null,
                r.getInspection() != null ? r.getInspection().getId() : null,
                r.getInspection() != null ? r.getInspection().getServiceType().getName() : null,
                r.getCreatedAt(),
                createdByUsername,
                r.getUpdatedAt(),
                updatedByUsername
        );
    }
}

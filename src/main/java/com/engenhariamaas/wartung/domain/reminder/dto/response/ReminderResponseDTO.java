package com.engenhariamaas.wartung.domain.reminder.dto.response;

import com.engenhariamaas.wartung.domain.reminder.Reminder;
import com.engenhariamaas.wartung.domain.reminder.ReminderKind;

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
        ReminderKind kind,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    // Com só a inspeção vinculada, o cliente é derivado dela.
    public ReminderResponseDTO(Reminder r) {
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
                r.getKind(),
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}

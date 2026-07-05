package com.engenhariamaas.inspection.domain.notification.dto.response;

import com.engenhariamaas.inspection.domain.notification.Notification;

import java.time.LocalDateTime;

public record NotificationResponseDTO(
        Long id,
        String type,
        String title,
        String message,
        Long referenceId,
        boolean read,
        LocalDateTime createdAt
) {

    public NotificationResponseDTO(Notification notification) {
        this(
                notification.getId(),
                notification.getType().name(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getReferenceId(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}

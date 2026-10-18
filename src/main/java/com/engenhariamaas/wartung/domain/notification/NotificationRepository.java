package com.engenhariamaas.wartung.domain.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Notification> findByUserIdAndReadOrderByCreatedAtDesc(Long userId, boolean read, Pageable pageable);

    Optional<Notification> findFirstByUserIdAndTypeOrderByCreatedAtDesc(Long userId, NotificationType type);

    long countByUserIdAndReadFalse(Long userId);

    boolean existsByReferenceIdAndTypeAndUserId(Long referenceId, NotificationType type, Long userId);

    boolean existsByReferenceIdAndTypeAndUserIdAndCreatedAtAfter(Long referenceId, NotificationType type, Long userId,
                                                                 LocalDateTime createdAt);
}

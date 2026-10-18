package com.engenhariamaas.wartung.domain.notification;

import com.engenhariamaas.wartung.domain.notification.dto.response.NotificationResponseDTO;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.domain.user.preference.PreferenceNames;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;

    @Transactional(readOnly = true)
    public Page<NotificationResponseDTO> findAll(Long userId, Boolean onlyUnread, Pageable pageable) {
        Page<Notification> notifications = Boolean.TRUE.equals(onlyUnread)
                ? notificationRepository.findByUserIdAndReadOrderByCreatedAtDesc(userId, false, pageable)
                : notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        return notifications.map(NotificationResponseDTO::new);
    }

    /** Id da notificação mais recente do tipo para o usuário, ou nulo se ele nunca recebeu uma. */
    @Transactional(readOnly = true)
    public Long findLatestIdByType(Long userId, NotificationType type) {
        return notificationRepository.findFirstByUserIdAndTypeOrderByCreatedAtDesc(userId, type)
                .map(Notification::getId)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Notification does not belong to the current user");
        }

        notification.setRead(true);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.findByUserIdAndReadOrderByCreatedAtDesc(userId, false, Pageable.unpaged())
                .forEach(notification -> notification.setRead(true));
    }

    @Transactional
    public void create(Long userId, NotificationType type, String title, String message, Long referenceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!notificationsEnabled(userId)) {
            return;
        }

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceId(referenceId);

        notificationRepository.save(notification);
    }

    private boolean notificationsEnabled(Long userId) {
        return userPreferenceRepository.findByUserIdAndName(userId, PreferenceNames.SHOW_NOTIFICATIONS)
                .map(preference -> !"false".equalsIgnoreCase(preference.getValue()))
                .orElse(true);
    }
}

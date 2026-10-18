package com.engenhariamaas.wartung.domain.notification;

import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification notificationFor(Long id, Long userId) {
        User user = new User();
        user.setId(userId);

        Notification notification = new Notification();
        notification.setId(id);
        notification.setUser(user);
        notification.setType(NotificationType.INSPECTION_EXPIRED);
        notification.setTitle("title");
        notification.setMessage("message");
        return notification;
    }

    @Test
    void markAsReadShouldThrowWhenNotificationNotFound() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead(1L, 5L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Notification not found");
    }

    @Test
    void markAsReadShouldRejectWhenNotificationBelongsToAnotherUser() {
        Notification notification = notificationFor(1L, 5L);
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

        assertThatThrownBy(() -> notificationService.markAsRead(1L, 999L))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(notification.isRead()).isFalse();
    }

    @Test
    void markAsReadShouldMarkNotificationAsReadForOwner() {
        Notification notification = notificationFor(1L, 5L);
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(1L, 5L);

        assertThat(notification.isRead()).isTrue();
    }

    @Test
    void markAllAsReadShouldMarkOnlyFetchedUnreadNotifications() {
        Notification first = notificationFor(1L, 5L);
        Notification second = notificationFor(2L, 5L);

        when(notificationRepository.findByUserIdAndReadOrderByCreatedAtDesc(5L, false, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of(first, second)));

        notificationService.markAllAsRead(5L);

        assertThat(first.isRead()).isTrue();
        assertThat(second.isRead()).isTrue();
    }

    @Test
    void findLatestIdByTypeShouldReturnTheMostRecentNotificationId() {
        when(notificationRepository.findFirstByUserIdAndTypeOrderByCreatedAtDesc(5L, NotificationType.ABVTEX_IMPORT_FINISHED))
                .thenReturn(Optional.of(notificationFor(9L, 5L)));

        assertThat(notificationService.findLatestIdByType(5L, NotificationType.ABVTEX_IMPORT_FINISHED)).isEqualTo(9L);
    }

    @Test
    void findLatestIdByTypeShouldReturnNullWhenUserNeverReceivedOne() {
        when(notificationRepository.findFirstByUserIdAndTypeOrderByCreatedAtDesc(5L, NotificationType.ABVTEX_IMPORT_FINISHED))
                .thenReturn(Optional.empty());

        assertThat(notificationService.findLatestIdByType(5L, NotificationType.ABVTEX_IMPORT_FINISHED)).isNull();
    }

    @Test
    void countUnreadShouldDelegateToRepository() {
        when(notificationRepository.countByUserIdAndReadFalse(5L)).thenReturn(3L);

        assertThat(notificationService.countUnread(5L)).isEqualTo(3L);
    }
}

package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.notification.NotificationService;
import com.engenhariamaas.wartung.domain.notification.NotificationType;
import com.engenhariamaas.wartung.domain.notification.dto.response.NotificationLatestIdResponseDTO;
import com.engenhariamaas.wartung.domain.notification.dto.response.NotificationResponseDTO;
import com.engenhariamaas.wartung.domain.notification.dto.response.NotificationUnreadCountResponseDTO;
import com.engenhariamaas.wartung.infra.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public Page<NotificationResponseDTO> findAll(
            Authentication authentication,
            @RequestParam(required = false) Boolean onlyUnread,
            @PageableDefault(size = 20) Pageable pageable) {

        Long userId = UserDetailsImpl.idOf(authentication);
        return notificationService.findAll(userId, onlyUnread, pageable);
    }

    @GetMapping("/unread-count")
    public NotificationUnreadCountResponseDTO countUnread(Authentication authentication) {
        Long userId = UserDetailsImpl.idOf(authentication);
        return new NotificationUnreadCountResponseDTO(notificationService.countUnread(userId));
    }

    @GetMapping("/latest")
    public NotificationLatestIdResponseDTO findLatest(Authentication authentication,
                                                      @RequestParam NotificationType type) {
        Long userId = UserDetailsImpl.idOf(authentication);
        return new NotificationLatestIdResponseDTO(notificationService.findLatestIdByType(userId, type));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(Authentication authentication, @PathVariable Long id) {
        Long userId = UserDetailsImpl.idOf(authentication);
        notificationService.markAsRead(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Authentication authentication) {
        Long userId = UserDetailsImpl.idOf(authentication);
        notificationService.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }
}

package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.notification.NotificationScheduler;
import com.engenhariamaas.wartung.domain.notification.NotificationService;
import com.engenhariamaas.wartung.domain.notification.dto.response.NotificationResponseDTO;
import com.engenhariamaas.wartung.domain.notification.dto.response.NotificationUnreadCountResponseDTO;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final NotificationScheduler notificationScheduler;

    @GetMapping
    public Page<NotificationResponseDTO> findAll(
            Authentication authentication,
            @RequestParam(required = false) Boolean onlyUnread,
            @PageableDefault(size = 20) Pageable pageable) {

        Long userId = currentUserId(authentication);
        return notificationService.findAll(userId, onlyUnread, pageable);
    }

    @GetMapping("/unread-count")
    public NotificationUnreadCountResponseDTO countUnread(Authentication authentication) {
        Long userId = currentUserId(authentication);
        return new NotificationUnreadCountResponseDTO(notificationService.countUnread(userId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(Authentication authentication, @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        notificationService.markAsRead(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Authentication authentication) {
        Long userId = currentUserId(authentication);
        notificationService.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/test/generate-notifications")
    public ResponseEntity<Void> triggerNow() {
        notificationScheduler.generateExpirationNotifications();
        return ResponseEntity.noContent().build();
    }

    private Long currentUserId(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return user.getId();
    }
}

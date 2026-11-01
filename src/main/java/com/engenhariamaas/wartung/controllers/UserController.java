package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.user.UserService;
import com.engenhariamaas.wartung.domain.user.dto.request.*;
import com.engenhariamaas.wartung.domain.user.dto.response.UserResponseDTO;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceService;
import com.engenhariamaas.wartung.domain.user.preference.dto.response.UserPreferenceOptionsResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserPreferenceService userPreferenceService;

    @GetMapping("/me")
    public UserResponseDTO me(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username);
    }

    @PreAuthorize("#id == authentication.principal.user.id or hasRole('ADMIN')")
    @GetMapping("/{id}/avatar")
    public ResponseEntity<byte[]> getAvatar(@PathVariable Long id) {
        return userService.findAvatar(id)
                .map(avatar -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(avatar.contentType()))
                        .body(avatar.content()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody UserCreateRequestDTO dto) {
        UserResponseDTO created = userService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequestDTO dto) {
        return ResponseEntity.ok(userService.update(id, dto));
    }

    @PreAuthorize("hasAuthority('ROLE_CHANGE_OWN_PASSWORD')")
    @PutMapping("/me/password")
    public ResponseEntity<Void> updateMyPassword(Authentication authentication, @RequestBody @Valid UserPasswordUpdateRequestDTO dto) {
        String username = authentication.getName();
        userService.updatePassword(username, dto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me")
    public ResponseEntity<Void> updateMe(Authentication authentication, @RequestBody @Valid UserUpdateRequestDTO dto) {
        String username = authentication.getName();
        userService.updateMyProfile(username, dto);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateMyAvatar(Authentication authentication, @RequestParam("file") MultipartFile file) {
        String username = authentication.getName();
        userService.updateMyAvatar(username, file);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me/avatar")
    public ResponseEntity<Void> removeMyAvatar(Authentication authentication) {
        String username = authentication.getName();
        userService.removeMyAvatar(username);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> resetPassword(@PathVariable Long id, @RequestBody @Valid UserResetPasswordRequestDTO dto) {
        userService.resetPassword(id, dto.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/permissions")
    public ResponseEntity<Void> updatePermissions(@PathVariable Long id, @RequestBody @Valid UserPermissionUpdateRequestDTO request,
                                                  Authentication authentication) {
        userService.updatePermissions(id, request.permissions(), authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        userService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preferences/options")
    public UserPreferenceOptionsResponseDTO getPreferenceOptions() {
        return userPreferenceService.getAvailableOptions();
    }
}


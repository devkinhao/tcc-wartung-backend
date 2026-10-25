package com.engenhariamaas.wartung.domain.user.dto.response;

import com.engenhariamaas.wartung.domain.user.permission.Permission;
import com.engenhariamaas.wartung.domain.user.User;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

public record UserResponseDTO(
        Long id,
        String username,
        String fullName,
        String cpf,
        String email,
        String mobilePhone,
        String creaNumber,
        String profession,
        Boolean isActive,
        Set<String> permissions,
        String avatarUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public UserResponseDTO(User user) {
        this(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getCpf(),
                user.getEmail(),
                user.getMobilePhone(),
                user.getCreaNumber(),
                user.getProfession(),
                user.getIsActive(),
                user.getPermissions()
                        .stream()
                        .map(Permission::getName)
                        .collect(Collectors.toSet()),
                user.getAvatar() != null ? "/users/" + user.getId() + "/avatar" : null,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}


package com.engenhariamaas.wartung.domain.user.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UserPermissionUpdateRequestDTO(@NotNull Set<String> permissions) {
}

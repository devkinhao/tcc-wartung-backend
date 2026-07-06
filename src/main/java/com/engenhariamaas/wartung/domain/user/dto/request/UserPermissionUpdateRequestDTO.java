package com.engenhariamaas.wartung.domain.user.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record UserPermissionUpdateRequestDTO(@NotEmpty Set<String> permissions) {
}

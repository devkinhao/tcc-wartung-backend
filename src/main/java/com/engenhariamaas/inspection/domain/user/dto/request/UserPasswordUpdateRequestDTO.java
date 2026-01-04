package com.engenhariamaas.inspection.domain.user.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UserPasswordUpdateRequestDTO(@NotBlank String currentPassword, @NotBlank String newPassword) {
}

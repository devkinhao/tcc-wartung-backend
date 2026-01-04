package com.engenhariamaas.inspection.domain.user.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UserResetPasswordRequestDTO(@NotBlank String newPassword) {
}


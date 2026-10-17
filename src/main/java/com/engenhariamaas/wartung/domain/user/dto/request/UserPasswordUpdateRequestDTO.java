package com.engenhariamaas.wartung.domain.user.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UserPasswordUpdateRequestDTO(@NotBlank String currentPassword, @NotBlank @PasswordSize String newPassword) {
}

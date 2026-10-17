package com.engenhariamaas.wartung.controllers.auth.dto;

import com.engenhariamaas.wartung.domain.user.dto.request.PasswordSize;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequestDTO(@NotBlank String token, @NotBlank @PasswordSize String newPassword) {
}

package com.engenhariamaas.wartung.controllers.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequestDTO(@NotBlank String token, @NotBlank String newPassword) {
}

package com.engenhariamaas.inspection.domain.user.preference.dto;

import jakarta.validation.constraints.NotBlank;

public record UserPreferenceRequestDTO(@NotBlank String name, @NotBlank String value) {
}

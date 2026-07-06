package com.engenhariamaas.wartung.domain.user.preference.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UserPreferenceRequestDTO(@NotBlank String name, @NotBlank String value) {
}

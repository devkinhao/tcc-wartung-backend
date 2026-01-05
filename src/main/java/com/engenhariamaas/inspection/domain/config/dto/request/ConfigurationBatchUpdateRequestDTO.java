package com.engenhariamaas.inspection.domain.config.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record ConfigurationBatchUpdateRequestDTO(@NotEmpty Map<String, String> configurations) {
}


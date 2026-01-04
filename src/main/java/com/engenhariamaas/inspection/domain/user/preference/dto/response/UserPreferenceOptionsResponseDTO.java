package com.engenhariamaas.inspection.domain.user.preference.dto.response;

import java.util.List;
import java.util.Map;

public record UserPreferenceOptionsResponseDTO(Map<String, List<String>> options) {
}

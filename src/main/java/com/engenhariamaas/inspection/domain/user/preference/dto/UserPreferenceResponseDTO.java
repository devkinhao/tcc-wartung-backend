package com.engenhariamaas.inspection.domain.user.preference.dto;

import com.engenhariamaas.inspection.domain.user.preference.UserPreference;

public record UserPreferenceResponseDTO(String name, String value) {

    public UserPreferenceResponseDTO(UserPreference userPreference) {
        this(userPreference.getName(), userPreference.getValue());
    }
}


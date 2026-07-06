package com.engenhariamaas.wartung.domain.user.preference.dto.response;

import com.engenhariamaas.wartung.domain.user.preference.UserPreference;

public record UserPreferenceResponseDTO(String name, String value) {

    public UserPreferenceResponseDTO(UserPreference userPreference) {
        this(userPreference.getName(), userPreference.getValue());
    }
}


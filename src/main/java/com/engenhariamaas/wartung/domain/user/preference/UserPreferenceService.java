package com.engenhariamaas.wartung.domain.user.preference;

import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.domain.user.preference.dto.response.UserPreferenceOptionsResponseDTO;
import com.engenhariamaas.wartung.domain.user.preference.dto.request.UserPreferenceRequestDTO;
import com.engenhariamaas.wartung.domain.user.preference.dto.response.UserPreferenceResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserPreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final UserRepository userRepository;

    @Transactional
    public void updatePreference(String username, UserPreferenceRequestDTO dto) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        UserPreference preference = userPreferenceRepository
                .findByUserIdAndName(user.getId(), dto.name())
                .orElseGet(() -> new UserPreference(
                        user.getId(),
                        dto.name(),
                        dto.value(),
                        user
                ));

        preference.setValue(dto.value());

        userPreferenceRepository.save(preference);
    }

    @Transactional(readOnly = true)
    public List<UserPreferenceResponseDTO> findByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return userPreferenceRepository.findByUserId(user.getId())
                .stream()
                .map(UserPreferenceResponseDTO::new)
                .toList();
    }

    public UserPreferenceOptionsResponseDTO getAvailableOptions() {

        Map<String, List<String>> options = Map.of(
                PreferenceNames.LANGUAGE, List.of("pt_BR", "en_US"),
                PreferenceNames.THEME, List.of("light", "dark"),
                PreferenceNames.SHOW_NOTIFICATIONS, List.of("true", "false"),
                PreferenceNames.CHATBOT_ENABLED, List.of("true", "false"),
                PreferenceNames.NOTIFICATION_SOUND_ENABLED, List.of("true", "false")
        );

        return new UserPreferenceOptionsResponseDTO(options);
    }
}


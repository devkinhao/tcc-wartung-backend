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

        User user = findUserOrThrow(username);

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

        User user = findUserOrThrow(username);

        return userPreferenceRepository.findByUserId(user.getId())
                .stream()
                .map(UserPreferenceResponseDTO::new)
                .toList();
    }

    /** Idioma que o usuário escolheu, ou null quando nunca escolheu, para os e-mails automáticos. */
    @Transactional(readOnly = true)
    public String languageOf(Long userId) {
        return userPreferenceRepository.findByUserIdAndName(userId, PreferenceNames.LANGUAGE)
                .map(UserPreference::getValue)
                .orElse(null);
    }

    public UserPreferenceOptionsResponseDTO getAvailableOptions() {

        Map<String, List<String>> options = Map.of(
                PreferenceNames.LANGUAGE, List.of(PreferenceNames.LANGUAGE_PT_BR, PreferenceNames.LANGUAGE_EN_US),
                PreferenceNames.THEME, List.of("light", "dark"),
                PreferenceNames.SHOW_NOTIFICATIONS, List.of("true", "false"),
                PreferenceNames.CHATBOT_ENABLED, List.of("true", "false"),
                PreferenceNames.NOTIFICATION_SOUND_ENABLED, List.of("true", "false")
        );

        return new UserPreferenceOptionsResponseDTO(options);
    }

    private User findUserOrThrow(String username) {
        return userRepository.findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }
}

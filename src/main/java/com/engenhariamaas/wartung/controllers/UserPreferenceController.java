package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceService;
import com.engenhariamaas.wartung.domain.user.preference.dto.request.UserPreferenceRequestDTO;
import com.engenhariamaas.wartung.domain.user.preference.dto.response.UserPreferenceResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users/me/preferences")
@RequiredArgsConstructor
public class UserPreferenceController {

    private final UserPreferenceService  userPreferenceService;

    @GetMapping
    public ResponseEntity<List<UserPreferenceResponseDTO>> findMyPreferences(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(userPreferenceService.findByUsername(username));
    }

    @PutMapping
    public ResponseEntity<Void> updatePreference(Authentication authentication, @RequestBody @Valid UserPreferenceRequestDTO dto) {

        String username = authentication.getName();

        userPreferenceService.updatePreference(username, dto);
        return ResponseEntity.noContent().build();
    }

}


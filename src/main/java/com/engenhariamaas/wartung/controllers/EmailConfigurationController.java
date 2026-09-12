package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.config.dto.request.EmailSettingsUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.EmailSettingsResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Ao contrário do /configurations genérico (GET aberto a qualquer usuário
// autenticado), aqui o GET também é admin-only: host/username/from não são
// apropriados para um usuário não-admin ver.
@RestController
@RequestMapping("/configurations/email")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class EmailConfigurationController {

    private final ConfigurationService configurationService;

    @GetMapping
    public EmailSettingsResponseDTO get() {
        return configurationService.getEmailSettings();
    }

    @PutMapping
    public ResponseEntity<Void> update(@RequestBody @Valid EmailSettingsUpdateRequestDTO dto) {
        configurationService.updateEmailSettings(dto);
        return ResponseEntity.noContent().build();
    }

}

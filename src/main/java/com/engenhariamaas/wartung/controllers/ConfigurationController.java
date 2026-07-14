package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.config.dto.request.ConfigurationBatchUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.ConfigurationResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/configurations")
@RequiredArgsConstructor
public class ConfigurationController {

    private final ConfigurationService configurationService;

    @GetMapping
    public List<ConfigurationResponseDTO> findAll() {
        return configurationService.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ResponseEntity<Void> updateBatch(@RequestBody @Valid ConfigurationBatchUpdateRequestDTO dto) {
        configurationService.updateBatch(dto.configurations());
        return ResponseEntity.noContent().build();
    }

}


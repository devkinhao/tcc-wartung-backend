package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.config.ConfigurationService;
import com.engenhariamaas.inspection.domain.config.dto.request.ConfigurationBatchUpdateRequestDTO;
import com.engenhariamaas.inspection.domain.config.dto.response.ConfigurationResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/configurations")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ConfigurationController {

    private final ConfigurationService configurationService;

    @GetMapping
    public List<ConfigurationResponseDTO> findAll() {
        return configurationService.findAll();
    }

    /*
    @PutMapping("/{name}")
    public ResponseEntity<Void> update(@PathVariable String name, @RequestBody @Valid ConfigurationUpdateRequestDTO dto) {
        configurationService.update(name, dto.value());
        return ResponseEntity.noContent().build();
    }
    */

    @PutMapping
    public ResponseEntity<Void> updateBatch(@RequestBody @Valid ConfigurationBatchUpdateRequestDTO dto) {
        configurationService.updateBatch(dto.configurations());
        return ResponseEntity.noContent().build();
    }

}


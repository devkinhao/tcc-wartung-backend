package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.company.CompanyService;
import com.engenhariamaas.wartung.domain.company.dto.request.CompanyUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.company.dto.response.CompanyResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Dados cadastrais da própria Engenharia Maas ("Minha empresa").
 * Sem @PreAuthorize de propósito: liberado a qualquer usuário autenticado; não reintroduza o guard de ADMIN.
 */
@RestController
@RequestMapping("/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    public ResponseEntity<CompanyResponseDTO> getCompany() {
        return ResponseEntity.ok(companyService.getCompany());
    }

    @PutMapping
    public ResponseEntity<Void> update(@RequestBody @Valid CompanyUpdateRequestDTO dto) {
        companyService.updateCompany(dto);
        return ResponseEntity.noContent().build();
    }
}


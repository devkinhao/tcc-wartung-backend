package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.company.CompanyService;
import com.engenhariamaas.inspection.domain.company.dto.request.CompanyUpdateRequestDTO;
import com.engenhariamaas.inspection.domain.company.dto.response.CompanyResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/company")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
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


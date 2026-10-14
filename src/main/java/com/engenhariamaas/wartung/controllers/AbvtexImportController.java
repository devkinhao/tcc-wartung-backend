package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.abvtex.AbvtexImportService;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexImportPreviewDTO;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexImportStatusDTO;
import com.engenhariamaas.wartung.infra.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Importação das empresas e dos selos da lista da ABVTEX. Acesso restrito a administradores. */
@RestController
@RequestMapping("/abvtex-import")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AbvtexImportController {

    private final AbvtexImportService abvtexImportService;

    @GetMapping("/preview")
    public AbvtexImportPreviewDTO preview() {
        return abvtexImportService.preview();
    }

    @PostMapping
    public ResponseEntity<AbvtexImportStatusDTO> start(Authentication authentication) {
        Long userId = ((UserDetailsImpl) authentication.getPrincipal()).getUser().getId();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(abvtexImportService.start(userId));
    }

    @GetMapping("/status")
    public AbvtexImportStatusDTO status() {
        return abvtexImportService.status();
    }
}

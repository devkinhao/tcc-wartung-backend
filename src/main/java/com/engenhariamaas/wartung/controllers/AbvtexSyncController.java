package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.abvtex.AbvtexSyncService;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncPreviewDTO;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncStatusDTO;
import com.engenhariamaas.wartung.infra.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sincronização das empresas e dos selos com a lista da ABVTEX. */
@RestController
@RequestMapping("/abvtex-sync")
@RequiredArgsConstructor
public class AbvtexSyncController {

    private final AbvtexSyncService abvtexSyncService;

    @GetMapping("/preview")
    public AbvtexSyncPreviewDTO preview() {
        return abvtexSyncService.preview();
    }

    @PostMapping
    public ResponseEntity<AbvtexSyncStatusDTO> start(Authentication authentication) {
        Long userId = UserDetailsImpl.idOf(authentication);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(abvtexSyncService.start(userId));
    }

    @GetMapping("/status")
    public AbvtexSyncStatusDTO status() {
        return abvtexSyncService.status();
    }
}

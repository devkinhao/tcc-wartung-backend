package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeService;
import com.engenhariamaas.wartung.domain.serviceType.dto.request.ServiceTypeCreateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.dto.request.ServiceTypeUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.dto.response.ServiceTypeResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Consulta de tipos de serviço é liberada a qualquer usuário autenticado
 * (o formulário de nova inspeção precisa listá-los). A manutenção do cadastro
 * — criar, editar e excluir — é restrita a administradores.
 */
@RestController
@RequestMapping("/service-types")
@RequiredArgsConstructor
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    @GetMapping("/{id}")
    public ResponseEntity<ServiceTypeResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceTypeService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<ServiceTypeResponseDTO>> findAll() {
        return ResponseEntity.ok(serviceTypeService.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceTypeResponseDTO> create(@Valid @RequestBody ServiceTypeCreateRequestDTO dto) {
        ServiceTypeResponseDTO created = serviceTypeService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceTypeResponseDTO> update(@PathVariable Long id, @Valid @RequestBody ServiceTypeUpdateRequestDTO dto) {
        return ResponseEntity.ok(serviceTypeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

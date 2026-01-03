package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.inspection.InspectionService;
import com.engenhariamaas.inspection.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.inspection.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.inspection.domain.inspection.dto.response.InspectionDetailResponseDTO;
import com.engenhariamaas.inspection.domain.inspection.dto.response.InspectionListResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inspections")
public class InspectionController {

    @Autowired
    private InspectionService inspectionService;

    @GetMapping("/{id}")
    public ResponseEntity<InspectionDetailResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<InspectionListResponseDTO>> findAll(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(inspectionService.findAll(pageable));
    }

    @PostMapping(path = "/customers/{customerId}")
    public ResponseEntity<InspectionDetailResponseDTO> create(@PathVariable Long customerId, @Valid @RequestBody InspectionCreateRequestDTO dto) {
        InspectionDetailResponseDTO created = inspectionService.create(customerId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<InspectionDetailResponseDTO> update(@PathVariable Long id, @Valid @RequestBody InspectionUpdateRequestDTO dto) {
        return ResponseEntity.ok(inspectionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        inspectionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

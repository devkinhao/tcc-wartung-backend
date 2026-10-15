package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.inspection.InspectionService;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionDeactivateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionRenewRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionScheduleRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionDetailResponseDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionListResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inspections")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @GetMapping("/{id}")
    public ResponseEntity<InspectionDetailResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<InspectionListResponseDTO>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long serviceTypeId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer month,
            @PageableDefault(size = 20, sort = "expirationDate") Pageable pageable) {
        return ResponseEntity.ok(
                inspectionService.findAll(search, serviceTypeId, status, month, pageable));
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

    @PostMapping("/{id}/renew")
    public ResponseEntity<InspectionDetailResponseDTO> renew(@PathVariable Long id, @Valid @RequestBody InspectionRenewRequestDTO dto) {
        InspectionDetailResponseDTO renewed = inspectionService.renew(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(renewed);
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<InspectionDetailResponseDTO> deactivate(@PathVariable Long id, @Valid @RequestBody InspectionDeactivateRequestDTO dto) {
        return ResponseEntity.ok(inspectionService.deactivate(id, dto));
    }

    @PostMapping("/{id}/follow-up/notify")
    public ResponseEntity<InspectionDetailResponseDTO> notifyCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.notifyCustomer(id));
    }

    @PostMapping("/{id}/follow-up/schedule")
    public ResponseEntity<InspectionDetailResponseDTO> scheduleService(@PathVariable Long id, @Valid @RequestBody InspectionScheduleRequestDTO dto) {
        return ResponseEntity.ok(inspectionService.scheduleService(id, dto));
    }

    @PostMapping("/{id}/follow-up/cancel-schedule")
    public ResponseEntity<InspectionDetailResponseDTO> cancelSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.cancelSchedule(id));
    }

    @PostMapping("/{id}/follow-up/undo-service-done")
    public ResponseEntity<InspectionDetailResponseDTO> undoServiceDone(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.undoServiceDone(id));
    }

    @PostMapping("/{id}/follow-up/service-done")
    public ResponseEntity<InspectionDetailResponseDTO> markServiceDone(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.markServiceDone(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        inspectionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

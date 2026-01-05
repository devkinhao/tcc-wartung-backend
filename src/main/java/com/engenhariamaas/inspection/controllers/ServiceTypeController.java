package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.serviceType.ServiceTypeService;
import com.engenhariamaas.inspection.domain.serviceType.dto.response.ServiceTypeResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/service-types")
@RequiredArgsConstructor
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    @GetMapping
    public ResponseEntity<List<ServiceTypeResponseDTO>> findAll() {
        return ResponseEntity.ok(serviceTypeService.findAll());
    }
}


package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.city.CityService;
import com.engenhariamaas.inspection.domain.city.dto.response.CityResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cities")
public class CityController {

    @Autowired
    private CityService cityService;

    @GetMapping
    public ResponseEntity<List<CityResponseDTO>> findAll() {
        return ResponseEntity.ok(cityService.findAll());
    }
}

package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.customer.CustomerService;
import com.engenhariamaas.inspection.domain.customer.dto.CustomerDetailResponseDTO;
import com.engenhariamaas.inspection.domain.customer.dto.CustomerListResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDetailResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<CustomerListResponseDTO>> findAll() {
        return ResponseEntity.ok(customerService.findAll());
    }
}

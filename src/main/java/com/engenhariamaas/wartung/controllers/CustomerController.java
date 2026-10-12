package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.customer.CustomerService;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerCreateRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateAddressRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateContactsRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateGeneralRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.response.CustomerDetailResponseDTO;
import com.engenhariamaas.wartung.domain.customer.dto.response.CustomerListResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDetailResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<CustomerListResponseDTO>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Boolean isCustomer,
            @RequestParam(required = false) Boolean isActive,
            @PageableDefault(size = 20)
            @SortDefault.SortDefaults({
                    @SortDefault(sort = "activeInspections", direction = Sort.Direction.DESC),
                    @SortDefault(sort = "isCustomer", direction = Sort.Direction.DESC),
                    @SortDefault(sort = "legalName", direction = Sort.Direction.ASC)
            }) Pageable pageable) {

        return ResponseEntity.ok(customerService.findAll(search, city, isCustomer, isActive, pageable));
    }

    @PostMapping
    public ResponseEntity<CustomerDetailResponseDTO> create(@Valid @RequestBody CustomerCreateRequestDTO dto) {
        CustomerDetailResponseDTO created = customerService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}/general")
    public ResponseEntity<CustomerDetailResponseDTO> updateGeneral(@PathVariable Long id, @Valid @RequestBody CustomerUpdateGeneralRequestDTO dto) {
        return ResponseEntity.ok(customerService.updateGeneral(id, dto));
    }

    @PatchMapping("/{id}/contacts")
    public ResponseEntity<CustomerDetailResponseDTO> updateContacts(@PathVariable Long id, @Valid @RequestBody CustomerUpdateContactsRequestDTO dto) {
        return ResponseEntity.ok(customerService.updateContacts(id, dto));
    }

    @PatchMapping("/{id}/address")
    public ResponseEntity<CustomerDetailResponseDTO> updateAddress(@PathVariable Long id, @Valid @RequestBody CustomerUpdateAddressRequestDTO dto) {
        return ResponseEntity.ok(customerService.updateAddress(id, dto));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<CustomerDetailResponseDTO> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.deactivate(id));
    }

    @PostMapping("/{id}/reactivate")
    public ResponseEntity<CustomerDetailResponseDTO> reactivate(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.reactivate(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

}

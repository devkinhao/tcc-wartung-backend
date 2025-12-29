package com.engenhariamaas.inspection.domain.customer.dto.response;

import com.engenhariamaas.inspection.domain.address.dto.AddressResponseDTO;
import com.engenhariamaas.inspection.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.inspection.domain.customer.Customer;
import com.engenhariamaas.inspection.domain.inspection.dto.InspectionDetailResponseDTO;

import java.time.LocalDateTime;
import java.util.List;

public record CustomerDetailResponseDTO(Long id,
                                        String tradeName,
                                        String legalName,
                                        String cnpj,
                                        String phone,
                                        String mobilePhone,
                                        String email,
                                        Boolean isCustomer,
                                        AbvtexSealType abvtexSeal,
                                        AddressResponseDTO address,
                                        Long createdById,
                                        String createdByUsername,
                                        LocalDateTime createdAt,
                                        Long updatedById,
                                        String updatedByUsername,
                                        LocalDateTime updatedAt,
                                        List<InspectionDetailResponseDTO> inspections
                                        ) {

    public CustomerDetailResponseDTO(Customer customer, String createdByUsername, String updatedByUsername) {
        this(customer.getId(),
                customer.getTradeName(),
                customer.getLegalName(),
                customer.getCnpj(),
                customer.getPhone(),
                customer.getMobilePhone(),
                customer.getEmail(),
                customer.getIsCustomer(),
                customer.getAbvtexSeal(),
                new AddressResponseDTO(customer.getAddress()),
                customer.getCreatedBy(),
                createdByUsername,
                customer.getCreatedAt(),
                customer.getUpdatedBy(),
                updatedByUsername,
                customer.getUpdatedAt(),
                customer.getInspections().stream().map(InspectionDetailResponseDTO::new).toList());
    }
}

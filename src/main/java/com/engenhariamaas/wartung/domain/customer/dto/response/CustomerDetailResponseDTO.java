package com.engenhariamaas.wartung.domain.customer.dto.response;

import com.engenhariamaas.wartung.domain.address.dto.response.AddressResponseDTO;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionSummaryResponseDTO;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record CustomerDetailResponseDTO(Long id,
                                        String fantasyName,
                                        String legalName,
                                        String cnpj,
                                        String phone,
                                        String mobilePhone,
                                        String email,
                                        Boolean isCustomer,
                                        Boolean isActive,
                                        AbvtexSealType abvtexSeal,
                                        AddressResponseDTO address,
                                        Long createdById,
                                        String createdByUsername,
                                        LocalDateTime createdAt,
                                        Long updatedById,
                                        String updatedByUsername,
                                        LocalDateTime updatedAt,
                                        List<InspectionSummaryResponseDTO> inspections
                                        ) {

    public CustomerDetailResponseDTO(Customer customer, String createdByUsername, String updatedByUsername) {
        this(customer.getId(),
                customer.getFantasyName(),
                customer.getLegalName(),
                customer.getCnpj(),
                customer.getPhone(),
                customer.getMobilePhone(),
                customer.getEmail(),
                customer.getIsCustomer(),
                customer.getIsActive(),
                customer.getAbvtexSeal(),
                new AddressResponseDTO(customer.getAddress()),
                customer.getCreatedBy(),
                createdByUsername,
                customer.getCreatedAt(),
                customer.getUpdatedBy(),
                updatedByUsername,
                customer.getUpdatedAt(),
                customer.getInspections().stream()
                        .sorted(Comparator.comparing(Inspection::getIsActive).reversed()
                                .thenComparing(Inspection::getExpirationDate))
                        .map(InspectionSummaryResponseDTO::new).toList());
    }
}

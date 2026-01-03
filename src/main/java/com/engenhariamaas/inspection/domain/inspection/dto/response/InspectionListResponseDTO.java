package com.engenhariamaas.inspection.domain.inspection.dto.response;

import com.engenhariamaas.inspection.domain.inspection.Inspection;

import java.time.LocalDate;

public record InspectionListResponseDTO(Long id,
                                        String customerLegalName,
                                        LocalDate inspectionDate,
                                        String serviceTypeName,
                                        String notes,
                                        LocalDate expirationDate) {

    public InspectionListResponseDTO(Inspection inspection) {
        this(inspection.getId(),
                inspection.getCustomer().getLegalName(),
                inspection.getInspectionDate(),
                inspection.getServiceType().getName(),
                inspection.getNotes(),
                inspection.getExpirationDate());
    }
}

package com.engenhariamaas.inspection.domain.inspection.dto;

import com.engenhariamaas.inspection.domain.inspection.Inspection;
import com.engenhariamaas.inspection.domain.inspectionDocument.dto.InspectionDocumentResponseDTO;

import java.time.LocalDate;
import java.util.List;

public record InspectionDetailResponseDTO(Long id,
                                             LocalDate inspectionDate,
                                             String serviceType,
                                             String notes,
                                             LocalDate expirationDate,
                                             List<InspectionDocumentResponseDTO> documents
) {

    public InspectionDetailResponseDTO(Inspection inspection) {
        this(inspection.getId(),
                inspection.getInspectionDate(),
                inspection.getServiceType().getName(),
                inspection.getNotes(),
                inspection.getExpirationDate(),
                inspection.getDocuments().stream().map(InspectionDocumentResponseDTO::new).toList());
    }

}

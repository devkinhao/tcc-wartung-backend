package com.engenhariamaas.inspection.domain.inspection.dto;

import com.engenhariamaas.inspection.domain.inspection.Inspection;
import com.engenhariamaas.inspection.domain.inspectionDocument.dto.InspectionDocumentResponseDTO;
import com.engenhariamaas.inspection.domain.serviceType.dto.ServiceTypeResponseDTO;

import java.time.LocalDate;
import java.util.List;

public record InspectionDetailResponseDTO(Long id,
                                             LocalDate inspectionDate,
                                             ServiceTypeResponseDTO serviceType,
                                             String notes,
                                             LocalDate expirationDate,
                                             List<InspectionDocumentResponseDTO> documents
) {

    public InspectionDetailResponseDTO(Inspection inspection) {
        this(inspection.getId(),
                inspection.getInspectionDate(),
                new ServiceTypeResponseDTO(inspection.getServiceType()),
                inspection.getNotes(),
                inspection.getExpirationDate(),
                inspection.getDocuments().stream().map(InspectionDocumentResponseDTO::new).toList());
    }

}

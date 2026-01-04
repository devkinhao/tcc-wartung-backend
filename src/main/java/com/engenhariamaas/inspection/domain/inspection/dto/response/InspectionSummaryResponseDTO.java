package com.engenhariamaas.inspection.domain.inspection.dto.response;

import com.engenhariamaas.inspection.domain.inspection.Inspection;
import com.engenhariamaas.inspection.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import com.engenhariamaas.inspection.domain.serviceType.dto.response.ServiceTypeResponseDTO;

import java.time.LocalDate;
import java.util.List;

public record InspectionSummaryResponseDTO(Long id,
                                           LocalDate inspectionDate,
                                           ServiceTypeResponseDTO serviceType,
                                           String notes,
                                           LocalDate expirationDate,
                                           Boolean isActive,
                                           Boolean isRenewed,
                                           List<InspectionDocumentResponseDTO> documents
) {

    public InspectionSummaryResponseDTO(Inspection inspection) {
        this(inspection.getId(),
                inspection.getInspectionDate(),
                new ServiceTypeResponseDTO(inspection.getServiceType()),
                inspection.getNotes(),
                inspection.getExpirationDate(),
                inspection.getIsActive(),
                inspection.getIsRenewed(),
                inspection.getDocuments().stream().map(InspectionDocumentResponseDTO::new).toList());
    }

}

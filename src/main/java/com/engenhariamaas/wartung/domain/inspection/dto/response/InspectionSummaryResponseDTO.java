package com.engenhariamaas.wartung.domain.inspection.dto.response;

import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionFollowUpStatus;
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocument;
import com.engenhariamaas.wartung.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import com.engenhariamaas.wartung.domain.serviceType.dto.response.ServiceTypeResponseDTO;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record InspectionSummaryResponseDTO(Long id,
                                           LocalDate inspectionDate,
                                           ServiceTypeResponseDTO serviceType,
                                           String notes,
                                           String artNumber,
                                           String manufacturer,
                                           String model,
                                           String capacity,
                                           Integer cylinderCount,
                                           Integer btu,
                                           LocalDate expirationDate,
                                           Boolean isActive,
                                           Boolean isRenewed,
                                           InspectionDeactivationReason deactivationReason,
                                           InspectionFollowUpStatus followUpStatus,
                                           LocalDate customerNotifiedDate,
                                           boolean onHold,
                                           List<InspectionDocumentResponseDTO> documents
) {

    public InspectionSummaryResponseDTO(Inspection inspection) {
        this(inspection.getId(),
                inspection.getInspectionDate(),
                new ServiceTypeResponseDTO(inspection.getServiceType()),
                inspection.getNotes(),
                inspection.getArtNumber(),
                inspection.getManufacturer(),
                inspection.getModel(),
                inspection.getCapacity(),
                inspection.getCylinderCount(),
                inspection.getBtu(),
                inspection.getExpirationDate(),
                inspection.getIsActive(),
                inspection.getIsRenewed(),
                inspection.getDeactivationReason(),
                inspection.getFollowUpStatus(),
                inspection.getCustomerNotifiedDate(),
                Boolean.TRUE.equals(inspection.getOnHold()),
                inspection.getDocuments().stream()
                        .sorted(Comparator.comparing(InspectionDocument::getUploadDate))
                        .map(InspectionDocumentResponseDTO::new).toList());
    }

}

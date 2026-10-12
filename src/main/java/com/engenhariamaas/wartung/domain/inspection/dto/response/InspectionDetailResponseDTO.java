package com.engenhariamaas.wartung.domain.inspection.dto.response;

import com.engenhariamaas.wartung.domain.customer.dto.response.CustomerSummaryResponseDTO;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionFollowUpStatus;
import com.engenhariamaas.wartung.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import com.engenhariamaas.wartung.domain.serviceType.dto.response.ServiceTypeResponseDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record InspectionDetailResponseDTO(Long id,
                                             CustomerSummaryResponseDTO customer,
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
                                             Long createdById,
                                             String createdByUsername,
                                             LocalDateTime createdAt,
                                             Long updatedById,
                                             String updatedByUsername,
                                             LocalDateTime updatedAt,
                                             List<InspectionDocumentResponseDTO> documents
) {

    public InspectionDetailResponseDTO(Inspection inspection, String createdByUsername, String updatedByUsername) {
        this(inspection.getId(),
                new CustomerSummaryResponseDTO(inspection.getCustomer().getId(), inspection.getCustomer().getLegalName(), inspection.getCustomer().getCnpj()),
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
                inspection.getCreatedBy(),
                createdByUsername,
                inspection.getCreatedAt(),
                inspection.getUpdatedBy(),
                updatedByUsername,
                inspection.getUpdatedAt(),
                inspection.getDocuments().stream().map(InspectionDocumentResponseDTO::new).toList());
    }

}

package com.engenhariamaas.wartung.domain.inspectionDocument.dto.response;

import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocument;

import java.time.LocalDateTime;

public record InspectionDocumentResponseDTO(Long id,
                                            String description,
                                            String name,
                                            int size,
                                            LocalDateTime uploadDate
                                            ) {

    public InspectionDocumentResponseDTO(InspectionDocument inspectionDocument) {
        this(inspectionDocument.getId(),
                inspectionDocument.getDescription(),
                inspectionDocument.getName(),
                inspectionDocument.getSize(),
                inspectionDocument.getUploadDate());
    }

}

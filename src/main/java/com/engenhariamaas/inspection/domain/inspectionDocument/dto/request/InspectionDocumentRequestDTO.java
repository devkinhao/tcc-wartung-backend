package com.engenhariamaas.inspection.domain.inspectionDocument.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record InspectionDocumentRequestDTO(@NotBlank String description, @NotNull MultipartFile file) {
}

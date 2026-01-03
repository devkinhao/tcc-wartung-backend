package com.engenhariamaas.inspection.domain.inspection.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record InspectionCreateRequestDTO(@NotNull LocalDate inspectionDate,
                                         @NotNull LocalDate expirationDate,
                                         String notes,
                                         @NotNull Long serviceTypeId) {
}

package com.engenhariamaas.wartung.domain.inspection.dto.request;

import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import jakarta.validation.constraints.NotNull;

public record InspectionDeactivateRequestDTO(@NotNull InspectionDeactivationReason reason) {
}

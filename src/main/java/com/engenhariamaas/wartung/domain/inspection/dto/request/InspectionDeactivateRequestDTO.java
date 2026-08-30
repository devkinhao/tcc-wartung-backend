package com.engenhariamaas.wartung.domain.inspection.dto.request;

import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import jakarta.validation.constraints.NotNull;

/**
 * Encerra uma inspeção sem renovação. O motivo é obrigatório e fica registrado
 * na inspeção para rastreabilidade.
 */
public record InspectionDeactivateRequestDTO(@NotNull InspectionDeactivationReason reason) {
}

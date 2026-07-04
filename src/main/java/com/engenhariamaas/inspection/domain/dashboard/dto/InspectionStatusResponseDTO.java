package com.engenhariamaas.inspection.domain.dashboard.dto;

/**
 * Contagem de inspeções agrupadas por status de vencimento:
 * <ul>
 *   <li>{@code expired}        – vencimento anterior a hoje</li>
 *   <li>{@code nearExpiration} – vence dentro do prazo de alerta configurado (ver {@code DIAS_ALERTA_VENCIMENTO})</li>
 *   <li>{@code onTrack}        – vencimento após o prazo de alerta configurado</li>
 * </ul>
 */
public record InspectionStatusResponseDTO(
        long expired,
        long nearExpiration,
        long onTrack
) {
    public InspectionStatusResponseDTO(InspectionStatusProjection p) {
        this(
                p.getExpired()        != null ? p.getExpired()        : 0L,
                p.getNearExpiration() != null ? p.getNearExpiration() : 0L,
                p.getOnTrack()        != null ? p.getOnTrack()        : 0L
        );
    }
}

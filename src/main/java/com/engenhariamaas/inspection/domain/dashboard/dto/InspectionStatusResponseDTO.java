package com.engenhariamaas.inspection.domain.dashboard.dto;

/**
 * Contagem de inspeções agrupadas por status de vencimento:
 * <ul>
 *   <li>{@code expired}        – vencimento anterior a hoje</li>
 *   <li>{@code nearExpiration} – vence nos próximos 30 dias</li>
 *   <li>{@code onTrack}        – vencimento após 30 dias</li>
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

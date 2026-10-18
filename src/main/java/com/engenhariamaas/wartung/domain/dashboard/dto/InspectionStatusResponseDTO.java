package com.engenhariamaas.wartung.domain.dashboard.dto;

/**
 * {@code nearExpiration} usa o prazo de alerta configurado ({@code EXPIRATION_ALERT_DAYS}).
 * {@code renewed} são as inspeções substituídas por uma renovação e {@code inactive} as encerradas
 * sem renovação, as mesmas que a listagem de inspeções devolve nesses filtros.
 */
public record InspectionStatusResponseDTO(
        long expired,
        long nearExpiration,
        long onTrack,
        long renewed,
        long inactive
) {
    public InspectionStatusResponseDTO(InspectionStatusProjection p) {
        this(
                p.getExpired()        != null ? p.getExpired()        : 0L,
                p.getNearExpiration() != null ? p.getNearExpiration() : 0L,
                p.getOnTrack()        != null ? p.getOnTrack()        : 0L,
                p.getRenewed()        != null ? p.getRenewed()        : 0L,
                p.getInactive()       != null ? p.getInactive()       : 0L
        );
    }
}

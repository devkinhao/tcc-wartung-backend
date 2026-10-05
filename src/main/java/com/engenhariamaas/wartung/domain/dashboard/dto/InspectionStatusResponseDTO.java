package com.engenhariamaas.wartung.domain.dashboard.dto;

/** {@code nearExpiration} usa o prazo de alerta configurado ({@code EXPIRATION_ALERT_DAYS}). */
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

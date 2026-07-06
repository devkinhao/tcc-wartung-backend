package com.engenhariamaas.wartung.domain.dashboard.dto;

/** Projeção para a query de status das inspeções. */
public interface InspectionStatusProjection {
    Long getExpired();
    Long getNearExpiration();
    Long getOnTrack();
}

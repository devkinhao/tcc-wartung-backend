package com.engenhariamaas.wartung.domain.dashboard.dto;

public interface InspectionStatusProjection {
    Long getExpired();
    Long getNearExpiration();
    Long getOnTrack();
    Long getRenewed();
    Long getInactive();
}

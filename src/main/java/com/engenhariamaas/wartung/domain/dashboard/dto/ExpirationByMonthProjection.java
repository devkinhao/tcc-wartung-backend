package com.engenhariamaas.wartung.domain.dashboard.dto;

public interface ExpirationByMonthProjection {
    Integer getYear();
    Integer getMonth();
    Long getCount();
}

package com.engenhariamaas.inspection.domain.customer.dto.response;

import com.engenhariamaas.inspection.domain.customer.enums.AbvtexSealType;

import java.time.LocalDate;

public record CustomerListResponseDTO(Long id,
                                      String legalName,
                                      String cnpj,
                                      String city,
                                      boolean isCustomer,
                                      AbvtexSealType abvtexSeal,
                                      long activeInspections,
                                      LocalDate nextExpirationDate
                                      ) {
}

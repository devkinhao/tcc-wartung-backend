package com.engenhariamaas.inspection.domain.customer;

import java.time.LocalDate;

public interface CustomerListProjection {

    Long getId();
    String getLegalName();
    String getCnpj();
    String getCity();
    Boolean getIsCustomer();
    String getAbvtexSeal(); // enum vem como String
    Integer getActiveInspections();
    LocalDate getNextExpirationDate();
}


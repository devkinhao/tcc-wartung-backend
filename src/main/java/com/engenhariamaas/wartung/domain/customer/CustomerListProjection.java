package com.engenhariamaas.wartung.domain.customer;

import java.time.LocalDate;

public interface CustomerListProjection {

    Long getId();
    String getLegalName();
    String getCnpj();
    String getCity();
    Boolean getIsCustomer();
    Boolean getIsActive();
    String getAbvtexSeal(); // enum vem como String
    Integer getActiveInspections();
    LocalDate getNextExpirationDate();
}


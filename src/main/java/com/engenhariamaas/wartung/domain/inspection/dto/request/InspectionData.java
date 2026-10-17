package com.engenhariamaas.wartung.domain.inspection.dto.request;

import java.time.LocalDate;

/** Dados da inspeção comuns ao cadastro, à edição e à renovação, para o serviço tratá-los num lugar só. */
public interface InspectionData {

    LocalDate inspectionDate();

    LocalDate expirationDate();

    String notes();

    String artNumber();

    String manufacturer();

    String model();

    String capacity();

    Integer cylinderCount();

    Integer btu();
}

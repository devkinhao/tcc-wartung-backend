package com.engenhariamaas.wartung.domain.report.dto;

import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InspectionExpiringReportItemDTO {

    private Integer expirationYear;
    private Integer expirationMonth;
    private String customerName;

    private LocalDate inspectionDate;
    private String serviceName;
    private ServiceCategory serviceCategory;
    private String notes;
    private LocalDate expirationDate;

    private String artNumber;
    private String manufacturer;
    private String model;
    private String capacity;
    private Integer cylinderCount;
    private Integer btu;
}

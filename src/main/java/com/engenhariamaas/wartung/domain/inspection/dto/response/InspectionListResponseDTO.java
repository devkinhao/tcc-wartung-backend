package com.engenhariamaas.wartung.domain.inspection.dto.response;

import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionFollowUpStatus;
import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;

import java.time.LocalDate;

public record InspectionListResponseDTO(Long id,
                                        String customerLegalName,
                                        String customerMobilePhone,
                                        String customerEmail,
                                        String customerCity,
                                        LocalDate inspectionDate,
                                        String serviceTypeName,
                                        ServiceCategory serviceCategory,
                                        String manufacturer,
                                        String model,
                                        String capacity,
                                        Integer cylinderCount,
                                        Integer btu,
                                        String notes,
                                        LocalDate expirationDate,
                                        Boolean isActive,
                                        Boolean isRenewed,
                                        InspectionDeactivationReason deactivationReason,
                                        InspectionFollowUpStatus followUpStatus,
                                        LocalDate customerNotifiedDate,
                                        boolean onHold) {

    public InspectionListResponseDTO(Inspection inspection) {
        this(inspection.getId(),
                inspection.getCustomer().getLegalName(),
                inspection.getCustomer().getMobilePhone(),
                inspection.getCustomer().getEmail(),
                cityNameOf(inspection.getCustomer()),
                inspection.getInspectionDate(),
                inspection.getServiceType().getName(),
                inspection.getServiceType().getCategory(),
                inspection.getManufacturer(),
                inspection.getModel(),
                inspection.getCapacity(),
                inspection.getCylinderCount(),
                inspection.getBtu(),
                inspection.getNotes(),
                inspection.getExpirationDate(),
                inspection.getIsActive(),
                inspection.getIsRenewed(),
                inspection.getDeactivationReason(),
                inspection.getFollowUpStatus(),
                inspection.getCustomerNotifiedDate(),
                Boolean.TRUE.equals(inspection.getOnHold()));
    }

    private static String cityNameOf(Customer customer) {
        if (customer.getAddress() == null || customer.getAddress().getCity() == null) {
            return null;
        }
        return customer.getAddress().getCity().getName();
    }
}

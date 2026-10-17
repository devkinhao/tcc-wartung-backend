package com.engenhariamaas.wartung.domain.report;

import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.report.dto.CompanyReportItemDTO;
import com.engenhariamaas.wartung.domain.report.dto.InspectionExpiringReportItemDTO;
import com.engenhariamaas.wartung.domain.report.dto.InspectionOverdueReportItemDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Customer, Long> {

    @Query("""
            SELECT new com.engenhariamaas.wartung.domain.report.dto.CompanyReportItemDTO(
                c.legalName,
                c.fantasyName,
                c.cnpj,
                CAST(c.abvtexSeal AS string),
                c.isCustomer,
                c.phone,
                c.mobilePhone,
                c.email,
                c.address.street,
                c.address.number,
                c.address.complement,
                c.address.neighborhood,
                c.address.zipCode,
                c.address.city.name
            )
            FROM Customer c
            WHERE c.isActive = :active
              AND (:isCustomer IS NULL OR c.isCustomer = :isCustomer)
              AND (:abvtexSeal IS NULL OR CAST(c.abvtexSeal AS string) = :abvtexSeal)
              AND (:city IS NULL OR c.address.city.name = :city)
            ORDER BY c.legalName ASC
            """)
    List<CompanyReportItemDTO> findCompanyReport(
            @Param("active") boolean active,
            @Param("isCustomer") Boolean isCustomer,
            @Param("abvtexSeal") String abvtexSeal,
            @Param("city") String city
    );

    @Query("""
            SELECT new com.engenhariamaas.wartung.domain.report.dto.InspectionExpiringReportItemDTO(
                YEAR(i.expirationDate),
                MONTH(i.expirationDate),
                i.customer.legalName,
                i.inspectionDate,
                i.serviceType.name,
                i.serviceType.category,
                i.notes,
                i.expirationDate,
                i.artNumber,
                i.manufacturer,
                i.model,
                i.capacity,
                i.cylinderCount,
                i.btu
            )
            FROM Inspection i
            WHERE i.isActive = true
              AND i.customer.isActive = true
              AND i.customer.isCustomer = true
              AND i.expirationDate >= :today
              AND i.expirationDate < :maxDate
            ORDER BY
                YEAR(i.expirationDate)  ASC,
                MONTH(i.expirationDate) ASC,
                i.customer.legalName    ASC,
                i.expirationDate        ASC
            """)
    List<InspectionExpiringReportItemDTO> findExpiringInspectionsReport(
            @Param("today") LocalDate today,
            @Param("maxDate") LocalDate maxDate
    );

    @Query("""
            SELECT new com.engenhariamaas.wartung.domain.report.dto.InspectionOverdueReportItemDTO(
                i.customer.legalName,
                i.inspectionDate,
                i.serviceType.name,
                i.serviceType.category,
                i.notes,
                i.expirationDate,
                i.artNumber,
                i.manufacturer,
                i.model,
                i.capacity,
                i.cylinderCount,
                i.btu
            )
            FROM Inspection i
            WHERE i.isActive = true
              AND i.customer.isActive = true
              AND i.customer.isCustomer = true
              AND i.expirationDate < CURRENT_DATE
            ORDER BY
                i.customer.legalName ASC,
                i.expirationDate     ASC
            """)
    List<InspectionOverdueReportItemDTO> findOverdueInspectionsReport();
}
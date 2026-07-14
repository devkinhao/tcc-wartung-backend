package com.engenhariamaas.wartung.domain.inspection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InspectionRepository extends JpaRepository<Inspection, Long> {

    Optional<Inspection> findById(Long id);

    boolean existsByCustomerId(Long customerId);

    List<Inspection> findByCustomerIdAndIsActiveTrue(Long customerId);

    boolean existsByServiceTypeId(Long serviceTypeId);

    @Query("""
    SELECT i FROM Inspection i
    JOIN i.customer c
    WHERE i.isActive = true
      AND c.isActive = true
      AND c.isCustomer = true
      AND i.expirationDate <= :alertThreshold
    """)
    List<Inspection> findActiveForExpirationAlert(@Param("alertThreshold") LocalDate alertThreshold);

    @Query("""
    SELECT i FROM Inspection i
    WHERE i.isActive = true
      AND i.customer.isActive = true
      AND i.customer.isCustomer = true
      AND (:search IS NULL
           OR LOWER(i.customer.legalName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(i.serviceType.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
      AND (:status IS NULL
           OR (:status = 'expired' AND i.expirationDate < :today)
           OR (:status = 'near' AND i.expirationDate BETWEEN :today AND :alertThreshold)
           OR (:status = 'ok' AND i.expirationDate > :alertThreshold))
    """)
    Page<Inspection> search(@Param("search") String search,
                            @Param("status") String status,
                            @Param("today") LocalDate today,
                            @Param("alertThreshold") LocalDate alertThreshold,
                            Pageable pageable);
}
package com.engenhariamaas.wartung.domain.inspection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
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
              AND c.isCustomer = true
              AND i.expirationDate <= :alertThreshold
            """)
    List<Inspection> findActiveForExpirationAlert(@Param("alertThreshold") LocalDate alertThreshold);

    // Um campo só procura na empresa e no equipamento. Comparação normalizada (fn_normalizar_busca,
    // V11): "nsg" acha "N.S.G.Facção Ltda". Fabricante e modelo são comparados juntos, então
    // "schulz msv" acha SCHULZ / MSV 20 MAX. As observações entram porque nas inspeções vindas do
    // sistema antigo o equipamento está escrito ali ("Schulz msv 20/320"), não nos campos próprios
    // — e a lista as exibe ao lado do serviço. Busca vazia após normalizar é tratada como sem filtro.
    // Situação: vencidas/próximas/em dia valem só para as ativas; "renewed" são as substituídas por
    // uma renovação e "inactive" as encerradas sem renovação. Mês: vencimento naquele mês, de
    // qualquer ano.
    @EntityGraph(attributePaths = {"customer", "customer.address.city", "serviceType"})
    @Query("""
            SELECT i FROM Inspection i
            WHERE (:search IS NULL
                   OR CAST(function('fn_normalizar_busca', CAST(:search AS string)) AS string) = ''
                   OR CAST(function('fn_normalizar_busca', i.customer.legalName) AS string)
                      LIKE CONCAT('%', CAST(function('fn_normalizar_busca', CAST(:search AS string)) AS string), '%')
                   OR CAST(function('fn_normalizar_busca',
                               CONCAT(COALESCE(i.manufacturer, ''), COALESCE(i.model, ''))) AS string)
                      LIKE CONCAT('%', CAST(function('fn_normalizar_busca', CAST(:search AS string)) AS string), '%')
                   OR CAST(function('fn_normalizar_busca', i.notes) AS string)
                      LIKE CONCAT('%', CAST(function('fn_normalizar_busca', CAST(:search AS string)) AS string), '%'))
              AND (:serviceTypeId IS NULL OR i.serviceType.id = :serviceTypeId)
              AND (:status IS NULL
                   OR (:status = 'renewed' AND i.isActive = false AND i.isRenewed = true)
                   OR (:status = 'inactive' AND i.isActive = false AND COALESCE(i.isRenewed, false) = false)
                   OR (i.isActive = true
                       AND ((:status = 'expired' AND i.expirationDate < :today)
                            OR (:status = 'near' AND i.expirationDate BETWEEN :today AND :alertThreshold)
                            OR (:status = 'ok' AND i.expirationDate > :alertThreshold))))
              AND (:month IS NULL OR EXTRACT(MONTH FROM i.expirationDate) = :month)
            """)
    Page<Inspection> search(@Param("search") String search,
                            @Param("serviceTypeId") Long serviceTypeId,
                            @Param("status") String status,
                            @Param("month") Integer month,
                            @Param("today") LocalDate today,
                            @Param("alertThreshold") LocalDate alertThreshold,
                            Pageable pageable);
}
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

    /**
     * Listagem de inspeções. Inclui as arquivadas (renovadas ou encerradas) para
     * que o histórico e seus documentos sejam pesquisáveis sem passar pela ficha
     * da empresa — o serviço as joga para o fim (sort por isActive desc). Inclui
     * também inspeções de empresas encerradas (customer.isActive = false), para
     * que o histórico permaneça pesquisável.
     *
     * O filtro de status (expired/near/ok) é sobre vencimento e só faz sentido
     * para inspeções vivas — quando informado, restringe a isActive = true.
     *
     * O @EntityGraph carrega cliente, cidade do cliente e tipo de serviço junto
     * com a página: o InspectionListResponseDTO lê os três, e sem isso cada
     * linha dispararia até 3 SELECTs extras (N+1). São todos @ManyToOne, então
     * o fetch join não interfere na paginação. `address` é @Embedded — já vem
     * na linha do cliente; o que é lazy de verdade é `address.city`.
     */
    @EntityGraph(attributePaths = {"customer", "customer.address.city", "serviceType"})
    @Query("""
    SELECT i FROM Inspection i
    WHERE (:search IS NULL
           OR LOWER(i.customer.legalName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
      AND (:serviceTypeId IS NULL OR i.serviceType.id = :serviceTypeId)
      AND (:manufacturer IS NULL
           OR LOWER(i.manufacturer) LIKE LOWER(CONCAT('%', CAST(:manufacturer AS string), '%')))
      AND (:model IS NULL
           OR LOWER(i.model) LIKE LOWER(CONCAT('%', CAST(:model AS string), '%')))
      AND (:status IS NULL
           OR (i.isActive = true
               AND ((:status = 'expired' AND i.expirationDate < :today)
                    OR (:status = 'near' AND i.expirationDate BETWEEN :today AND :alertThreshold)
                    OR (:status = 'ok' AND i.expirationDate > :alertThreshold))))
    """)
    Page<Inspection> search(@Param("search") String search,
                            @Param("serviceTypeId") Long serviceTypeId,
                            @Param("manufacturer") String manufacturer,
                            @Param("model") String model,
                            @Param("status") String status,
                            @Param("today") LocalDate today,
                            @Param("alertThreshold") LocalDate alertThreshold,
                            Pageable pageable);
}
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

    /**
     * Listagem de inspeções. Inclui as arquivadas (renovadas ou encerradas) para
     * que o histórico e seus documentos sejam pesquisáveis sem passar pela ficha
     * da empresa — o serviço as joga para o fim (sort por isActive desc). Empresa
     * com soft delete (customer.isActive = false) continua fora.
     *
     * O filtro de status (expired/near/ok) é sobre vencimento e só faz sentido
     * para inspeções vivas — quando informado, restringe a isActive = true.
     */
    @Query("""
    SELECT i FROM Inspection i
    WHERE i.customer.isActive = true
      AND (:search IS NULL
           OR LOWER(i.customer.legalName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(i.serviceType.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
      AND (:status IS NULL
           OR (i.isActive = true
               AND ((:status = 'expired' AND i.expirationDate < :today)
                    OR (:status = 'near' AND i.expirationDate BETWEEN :today AND :alertThreshold)
                    OR (:status = 'ok' AND i.expirationDate > :alertThreshold))))
    """)
    Page<Inspection> search(@Param("search") String search,
                            @Param("status") String status,
                            @Param("today") LocalDate today,
                            @Param("alertThreshold") LocalDate alertThreshold,
                            Pageable pageable);
}
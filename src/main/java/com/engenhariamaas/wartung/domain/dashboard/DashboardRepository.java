package com.engenhariamaas.wartung.domain.dashboard;

import com.engenhariamaas.wartung.domain.dashboard.dto.*;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositório dedicado às consultas analíticas do dashboard.
 * Usa native queries para eficiência máxima — sem carregar entidades completas.
 *
 * <p>Todas as queries respeitam {@code LOG_ATIVO = true} explicitamente,
 * pois o filtro {@code @Where} do Hibernate não é aplicado em native queries.
 *
 * <p>Queries 1, 2 e 3 incluem JOIN com {@code cliente} para garantir que apenas
 * inspeções de empresas ativas e marcadas como cliente sejam contabilizadas.
 * A query 4 também considera apenas empresas ativas marcadas como cliente.
 */
@Repository
public interface DashboardRepository extends JpaRepository<Inspection, Long> {

    // ── 1. Status das inspeções (apenas clientes ativos) ───────────────────

    @Query(value = """
            SELECT
                COUNT(CASE WHEN i.dat_vencimento <  CURRENT_DATE                    THEN 1 END) AS expired,
                COUNT(CASE WHEN i.dat_vencimento >= CURRENT_DATE
                            AND i.dat_vencimento <= :alertThreshold                  THEN 1 END) AS nearExpiration,
                COUNT(CASE WHEN i.dat_vencimento >  :alertThreshold                  THEN 1 END) AS onTrack
            FROM inspecao i
            JOIN cliente c ON c.cod_cliente = i.cod_cliente
            WHERE i.log_ativo = true
              AND c.log_ativo = true
              AND c.log_cliente = true
            """, nativeQuery = true)
    InspectionStatusProjection findInspectionStatus(@Param("alertThreshold") LocalDate alertThreshold);


    // ── 2. Vencimentos por mês — próximos 12 meses (apenas clientes ativos) ─

    @Query(value = """
            SELECT
                EXTRACT(YEAR  FROM i.dat_vencimento)::int AS year,
                EXTRACT(MONTH FROM i.dat_vencimento)::int AS month,
                COUNT(*)                                  AS count
            FROM inspecao i
            JOIN cliente c ON c.cod_cliente = i.cod_cliente
            WHERE i.log_ativo = true
              AND c.log_ativo = true
              AND c.log_cliente = true
              AND i.dat_vencimento >= CURRENT_DATE
              AND i.dat_vencimento <  CURRENT_DATE + INTERVAL '12 months'
            GROUP BY year, month
            ORDER BY year, month
            """, nativeQuery = true)
    List<ExpirationByMonthProjection> findExpirationsByMonth();


    // ── 3. Serviços mais solicitados ────────────────────────────────────────

    @Query(value = """
            SELECT
                s.des_servico         AS serviceName,
                COUNT(i.cod_inspecao) AS count
            FROM inspecao i
            JOIN servico s ON s.cod_servico = i.cod_servico
            JOIN cliente c ON c.cod_cliente = i.cod_cliente
            WHERE i.log_ativo = true
              AND c.log_ativo = true
              AND c.log_cliente = true
            GROUP BY s.des_servico
            ORDER BY count DESC
            """, nativeQuery = true)
    List<ServiceRankingProjection> findServiceRanking();


    // ── 5. Contagem de empresas (total / clientes / não-clientes / inativas) ─

    @Query(value = """
            SELECT
                COUNT(CASE WHEN c.log_ativo = true                              THEN 1 END) AS total,
                COUNT(CASE WHEN c.log_ativo = true AND c.log_cliente = true      THEN 1 END) AS clients,
                COUNT(CASE WHEN c.log_ativo = true AND c.log_cliente IS NOT TRUE THEN 1 END) AS nonClients,
                COUNT(CASE WHEN c.log_ativo = false                             THEN 1 END) AS inactive
            FROM cliente c
            """, nativeQuery = true)
    CompanyCountsProjection findCompanyCounts();


    // ── 4. Clientes por cidade ──────────────────────────────────────────────

    @Query(value = """
            SELECT
                ci.nom_cidade        AS city,
                COUNT(c.cod_cliente) AS count
            FROM cliente c
            JOIN cidade ci ON ci.cod_cidade = c.cod_cidade
            WHERE c.log_ativo = true
              AND c.log_cliente = true
            GROUP BY ci.nom_cidade
            ORDER BY count DESC
            """, nativeQuery = true)
    List<CustomersByCityProjection> findCustomersByCity();
}
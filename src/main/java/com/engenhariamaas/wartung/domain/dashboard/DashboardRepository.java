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
 * Salvo findCompanyCounts, só considera empresas e inspeções ativas de clientes. Em
 * findInspectionStatus, as renovadas e as inativas são contadas de todas as empresas, como a
 * listagem de inspeções, pois deixar de ser cliente encerra as inspeções ativas da empresa.
 */
@Repository
public interface DashboardRepository extends JpaRepository<Inspection, Long> {

    @Query(value = """
            SELECT
                COUNT(CASE WHEN i.log_ativo = true AND i.dat_vencimento <  CURRENT_DATE   THEN 1 END) AS expired,
                COUNT(CASE WHEN i.log_ativo = true AND i.dat_vencimento >= CURRENT_DATE
                            AND i.dat_vencimento <= :alertThreshold                  THEN 1 END) AS nearExpiration,
                COUNT(CASE WHEN i.log_ativo = true AND i.dat_vencimento >  :alertThreshold THEN 1 END) AS onTrack,
                COUNT(CASE WHEN i.log_ativo = false AND i.log_renovada = true        THEN 1 END) AS renewed,
                COUNT(CASE WHEN i.log_ativo = false AND i.log_renovada IS NOT TRUE   THEN 1 END) AS inactive
            FROM inspecao i
            JOIN cliente c ON c.cod_cliente = i.cod_cliente
            WHERE i.log_ativo = false
               OR (c.log_ativo = true AND c.log_cliente = true)
            """, nativeQuery = true)
    InspectionStatusProjection findInspectionStatus(@Param("alertThreshold") LocalDate alertThreshold);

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

    @Query(value = """
            SELECT
                COUNT(*)                                                        AS total,
                COUNT(CASE WHEN c.log_ativo = true AND c.log_cliente = true      THEN 1 END) AS clients,
                COUNT(CASE WHEN c.log_ativo = true AND c.log_cliente IS NOT TRUE THEN 1 END) AS nonClients,
                COUNT(CASE WHEN c.log_ativo = false                             THEN 1 END) AS inactive
            FROM cliente c
            """, nativeQuery = true)
    CompanyCountsProjection findCompanyCounts();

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
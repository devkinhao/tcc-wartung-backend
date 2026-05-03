package com.engenhariamaas.inspection.domain.report;

import com.engenhariamaas.inspection.domain.customer.Customer;
import com.engenhariamaas.inspection.domain.report.dto.CompanyReportItemDTO;
import com.engenhariamaas.inspection.domain.report.dto.InspectionExpiringReportItemDTO;
import com.engenhariamaas.inspection.domain.report.dto.InspectionOverdueReportItemDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório dedicado às consultas dos relatórios.
 *
 * <p>Usa JPQL (não native query) para aproveitar o mapeamento de entidades
 * e evitar repetir nomes de colunas. A projeção via construtor garante
 * que apenas os campos necessários sejam carregados.
 *
 * <p>O filtro {@code c.isActive = true} é redundante com o {@code @Where}
 * do Hibernate, mas está explícito para deixar a intenção clara nas queries.
 */
@Repository
public interface ReportRepository extends JpaRepository<Customer, Long> {

    // ── Relatório 1 — Empresas ───────────────────────────────────────────────

    /**
     * Retorna empresas ativas com filtros opcionais.
     *
     * @param isCustomer  {@code null} = todas | {@code true} = apenas clientes |
     *                    {@code false} = apenas não-clientes
     * @param abvtexSeal  valor do enum {@code AbvtexSealType} como String,
     *                    ou {@code null} para não filtrar
     * @param city        nome da cidade ou {@code null} para não filtrar
     */
    @Query("""
            SELECT new com.engenhariamaas.inspection.domain.report.dto.CompanyReportItemDTO(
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
            WHERE c.isActive = true
              AND (:isCustomer IS NULL OR c.isCustomer = :isCustomer)
              AND (:abvtexSeal IS NULL OR CAST(c.abvtexSeal AS string) = :abvtexSeal)
              AND (:city IS NULL OR c.address.city.name = :city)
            ORDER BY c.legalName ASC
            """)
    List<CompanyReportItemDTO> findCompanyReport(
            @Param("isCustomer")  Boolean isCustomer,
            @Param("abvtexSeal")  String  abvtexSeal,
            @Param("city")        String  city
    );


    // ── Relatório 2 — Vencimentos por mês / cliente (próximos 12 meses) ──────

    /**
     * Retorna inspeções ativas de clientes ativos que vencem
     * nos próximos 12 meses, ordenadas por (ano, mês, cliente).
     *
     * <p>A ordenação garante que os grupos do .jrxml se formem corretamente
     * sem necessidade de ordenação adicional no service.
     */
    @Query("""
            SELECT new com.engenhariamaas.inspection.domain.report.dto.InspectionExpiringReportItemDTO(
                YEAR(i.expirationDate),
                MONTH(i.expirationDate),
                i.customer.legalName,
                i.inspectionDate,
                i.serviceType.name,
                i.notes,
                i.expirationDate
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
            @Param("today")   java.time.LocalDate today,
            @Param("maxDate") java.time.LocalDate maxDate
    );


    // ── Relatório 3 — Inspeções vencidas por cliente ─────────────────────────

    /**
     * Retorna inspeções ativas de clientes ativos com vencimento anterior
     * a hoje, ordenadas por (cliente, data de vencimento).
     */
    @Query("""
            SELECT new com.engenhariamaas.inspection.domain.report.dto.InspectionOverdueReportItemDTO(
                i.customer.legalName,
                i.inspectionDate,
                i.serviceType.name,
                i.notes,
                i.expirationDate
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
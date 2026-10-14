package com.engenhariamaas.wartung.domain.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByCnpj(String cnpj);

    @Query("SELECT c.id AS id, c.cnpj AS cnpj, c.legalName AS legalName, c.abvtexSeal AS abvtexSeal FROM Customer c")
    List<CustomerSealProjection> findAllSeals();

    @Query(
            value = """
        SELECT
            c.cod_cliente          AS id,
            c.nom_razao_social     AS legalName, 
            c.num_cnpj_cliente     AS cnpj,
            ci.nom_cidade          AS city,
            c.log_cliente          AS isCustomer,
            c.log_ativo            AS isActive,
            c.tip_selo_abvtex      AS abvtexSeal,
            COUNT(i.cod_inspecao)  AS activeInspections,
            MIN(i.dat_vencimento)  AS nextExpirationDate
        FROM cliente c
        JOIN cidade ci ON ci.cod_cidade = c.cod_cidade
        -- c.log_cliente na junção: não-clientes aparecem com 0 inspeções ativas.
        LEFT JOIN inspecao i
            ON i.cod_cliente = c.cod_cliente
            AND i.log_ativo = true
            AND c.log_cliente = true
        -- Empresas inativas (soft delete) continuam na listagem, sinalizadas por isActive.
        -- Casting explícito (::text, ::boolean, ::int) para os parâmetros opcionais.
        -- Nome e CNPJ comparados normalizados (minúsculas, sem acento, só letras/números —
        -- ver fn_normalizar_busca, migration V45): "nsg" acha "N.S.G.Facção Ltda", dígitos
        -- sem pontuação acham o CNPJ formatado. Busca vazia após normalizar (ex: só "-")
        -- é tratada como sem filtro, não como "não acha nada".
        WHERE (CAST(:search AS text) IS NULL
               OR fn_normalizar_busca(:search) = ''
               OR fn_normalizar_busca(c.nom_razao_social) LIKE '%' || fn_normalizar_busca(:search) || '%'
               OR fn_normalizar_busca(c.num_cnpj_cliente) LIKE '%' || fn_normalizar_busca(:search) || '%')
          AND (CAST(:city AS text) IS NULL OR ci.nom_cidade = :city)
          AND (CAST(:isCustomer AS boolean) IS NULL OR c.log_cliente = :isCustomer)
          AND (CAST(:isActive AS boolean) IS NULL OR c.log_ativo = :isActive)
        GROUP BY
            c.cod_cliente, c.nom_razao_social, c.num_cnpj_cliente, ci.nom_cidade, c.log_cliente, c.log_ativo, c.tip_selo_abvtex
        """,
            countQuery = """
        SELECT COUNT(DISTINCT c.cod_cliente)
        FROM cliente c
        JOIN cidade ci ON ci.cod_cidade = c.cod_cidade
        LEFT JOIN inspecao i ON i.cod_cliente = c.cod_cliente AND i.log_ativo = true AND c.log_cliente = true
        WHERE (CAST(:search AS text) IS NULL
               OR fn_normalizar_busca(:search) = ''
               OR fn_normalizar_busca(c.nom_razao_social) LIKE '%' || fn_normalizar_busca(:search) || '%'
               OR fn_normalizar_busca(c.num_cnpj_cliente) LIKE '%' || fn_normalizar_busca(:search) || '%')
          AND (CAST(:city AS text) IS NULL OR ci.nom_cidade = :city)
          AND (CAST(:isCustomer AS boolean) IS NULL OR c.log_cliente = :isCustomer)
          AND (CAST(:isActive AS boolean) IS NULL OR c.log_ativo = :isActive)
        """,
            nativeQuery = true
    )
    Page<CustomerListProjection> findCustomerListNative(
            @Param("search") String search,
            @Param("city") String city,
            @Param("isCustomer") Boolean isCustomer,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );
}